package com.lion.framework.security.provider;

import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import com.lion.common.core.domain.entity.SysUser;
import com.lion.common.core.domain.model.LoginUser;
import com.lion.common.core.domain.model.WxMiniappLoginUser;
import com.lion.common.utils.DateUtils;
import com.lion.common.utils.SecurityUtils;
import com.lion.framework.security.auth.WxMiniappAuthenticationToken;
import com.lion.framework.web.service.SysPermissionService;
import com.lion.system.service.ISysUserService;

/**
 * 微信小程序登录认证处理器
 *
 * <p>这个 Provider 只负责把“微信身份”转换成“系统用户”。
 * 具体包括：查找已绑定用户、必要时自动注册、补齐微信绑定信息，最后构建若依标准 LoginUser。</p>
 *
 * @author ruoyi
 */
@Component
public class WxMiniappAuthenticationProvider implements AuthenticationProvider
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private SysPermissionService permissionService;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException
    {
        WxMiniappAuthenticationToken authenticationToken = (WxMiniappAuthenticationToken) authentication;
        WxMiniappLoginUser wxUser = (WxMiniappLoginUser) authenticationToken.getPrincipal();

        if (wxUser == null || wxUser.getOpenId() == null || wxUser.getOpenId().isEmpty())
        {
            throw new AuthenticationServiceException("微信小程序 openId 不能为空");
        }

        // 第 1 步：优先按 appId + openId 查找已经绑定过的小程序用户。
        SysUser sysUser = userService.selectUserByWxOpenid(wxUser.getAppId(), wxUser.getOpenId());

        // 第 2 步：如果 openId 没命中，再尝试按 unionId 查找同一微信开放平台账号。
        // 命中后会把最新的小程序 openId/appId 回写到用户表，实现“同一个微信账号跨小程序绑定”的兼容。
        if ((sysUser == null) && wxUser.getUnionId() != null && !wxUser.getUnionId().isEmpty())
        {
            sysUser = userService.selectUserByWxUnionid(wxUser.getUnionId());
        }

        // 第 3 步：如果本地没有任何绑定用户，则自动创建一个小程序用户。
        if (sysUser == null)
        {
            sysUser = buildAndRegisterWechatUser(wxUser);
        }
        else
        {
            syncWechatIdentity(sysUser, wxUser);
        }

        Set<String> permissions = permissionService.getMenuPermission(sysUser);
        LoginUser loginUser = new LoginUser(sysUser.getUserId(), sysUser.getDeptId(), sysUser, permissions);
        WxMiniappAuthenticationToken result = new WxMiniappAuthenticationToken(loginUser, loginUser.getAuthorities());
        result.setDetails(authenticationToken.getDetails());
        return result;
    }

    /**
     * 自动注册小程序用户
     */
    private SysUser buildAndRegisterWechatUser(WxMiniappLoginUser wxUser)
    {
        SysUser sysUser = new SysUser();
        sysUser.setUserName(buildWechatUserName(wxUser.getOpenId()));
        sysUser.setNickName((wxUser.getNickName() == null || wxUser.getNickName().isEmpty()) ? "微信用户" : wxUser.getNickName());
        sysUser.setAvatar(wxUser.getAvatar());
        sysUser.setWxAppid(wxUser.getAppId());
        sysUser.setWxOpenid(wxUser.getOpenId());
        sysUser.setWxUnionid(wxUser.getUnionId());
        sysUser.setPassword(SecurityUtils.encryptPassword("wx_" + wxUser.getOpenId()));
        sysUser.setPwdUpdateDate(DateUtils.getNowDate());
        sysUser.setStatus("0");
        userService.registerUser(sysUser);
        return userService.selectUserByWxOpenid(wxUser.getAppId(), wxUser.getOpenId());
    }

    /**
     * 把最新的微信身份信息回写到本地用户
     */
    private void syncWechatIdentity(SysUser sysUser, WxMiniappLoginUser wxUser)
    {
        boolean needUpdate = false;
        if (!wxUser.getOpenId().equals(sysUser.getWxOpenid()))
        {
            sysUser.setWxOpenid(wxUser.getOpenId());
            needUpdate = true;
        }
        if (wxUser.getUnionId() != null && !wxUser.getUnionId().isEmpty()
                && !wxUser.getUnionId().equals(sysUser.getWxUnionid()))
        {
            sysUser.setWxUnionid(wxUser.getUnionId());
            needUpdate = true;
        }
        if (!wxUser.getAppId().equals(sysUser.getWxAppid()))
        {
            sysUser.setWxAppid(wxUser.getAppId());
            needUpdate = true;
        }
        if (wxUser.getAvatar() != null && !wxUser.getAvatar().isEmpty()
                && (sysUser.getAvatar() == null || sysUser.getAvatar().isEmpty()))
        {
            sysUser.setAvatar(wxUser.getAvatar());
            needUpdate = true;
        }
        if (wxUser.getNickName() != null && !wxUser.getNickName().isEmpty()
                && ("微信用户".equals(sysUser.getNickName()) || sysUser.getNickName() == null || sysUser.getNickName().isEmpty()))
        {
            sysUser.setNickName(wxUser.getNickName());
            needUpdate = true;
        }
        if (needUpdate)
        {
            userService.updateUserProfile(sysUser);
        }
    }

    /**
     * 生成小程序用户默认账号
     *
     * <p>sys_user.user_name 长度限制 30，因此这里使用固定前缀 + openId 截断值，避免溢出。</p>
     */
    private String buildWechatUserName(String openId)
    {
        String safeOpenId = openId == null ? "" : openId;
        safeOpenId = safeOpenId.length() > 20 ? safeOpenId.substring(0, 20) : safeOpenId;
        return "wx_" + safeOpenId;
    }

    @Override
    public boolean supports(Class<?> authentication)
    {
        return WxMiniappAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
