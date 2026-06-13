package com.lion.web.controller.system;

import java.util.Date;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.lion.common.constant.Constants;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.domain.entity.SysMenu;
import com.lion.common.core.domain.entity.SysUser;
import com.lion.common.core.domain.model.LoginBody;
import com.lion.common.core.domain.model.LoginUser;
import com.lion.common.core.domain.model.WxMiniappLoginBody;
import com.lion.common.core.domain.model.WxMiniappPhoneBody;
import com.lion.common.core.text.Convert;
import com.lion.common.utils.DateUtils;
import com.lion.common.utils.SecurityUtils;
import com.lion.common.utils.StringUtils;
import com.lion.framework.web.service.SysLoginService;
import com.lion.framework.web.service.SysPermissionService;
import com.lion.framework.web.service.TokenService;
import com.lion.framework.web.service.WxMiniappLoginService;
import com.lion.framework.web.service.WxMiniappSdkService;
import com.lion.system.service.ISysConfigService;
import com.lion.system.service.ISysMenuService;

/**
 * 登录验证
 * 
 * @author ruoyi
 */
@RestController
public class SysLoginController
{
    @Autowired
    private SysLoginService loginService;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private WxMiniappLoginService wxMiniappLoginService;

    @Autowired
    private WxMiniappSdkService wxMiniappSdkService;

    /**
     * 登录方法
     * 
     * @param loginBody 登录信息
     * @return 结果
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody LoginBody loginBody)
    {
        AjaxResult ajax = AjaxResult.success();
        // 生成令牌
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
                loginBody.getUuid());
        ajax.put(Constants.TOKEN, token);
        return ajax;
    }

    /**
     * 微信小程序登录
     *
     * <p>调用步骤：
     * 1. 小程序前端先执行 wx.login 获取 code；
     * 2. 后端通过 WxJava SDK 获取 openId/unionId；
     * 3. 交给 Spring Security 的自定义 Provider 查找或自动注册本地用户；
     * 4. 成功后复用若依现有 token 体系返回系统 token。</p>
     */
    @PostMapping("/wx/miniapp/login")
    public AjaxResult wxMiniappLogin(@RequestBody WxMiniappLoginBody loginBody)
    {
        AjaxResult ajax = AjaxResult.success();
        String token = wxMiniappLoginService.login(loginBody);
        ajax.put(Constants.TOKEN, token);
        return ajax;
    }

    /**
     * 微信小程序获取手机号
     *
     * <p>该接口已经切到 SDK 方案，后续做“手机号绑定登录/补全注册资料”时可以直接复用。</p>
     */
    @PostMapping("/wx/miniapp/phone")
    public AjaxResult wxMiniappPhone(@RequestBody WxMiniappPhoneBody phoneBody)
    {
        return AjaxResult.success(wxMiniappSdkService.getPhoneNumber(phoneBody));
    }

    /**
     * 获取用户信息
     * 
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public AjaxResult getInfo()
    {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        if (!loginUser.getPermissions().equals(permissions))
        {
            loginUser.setPermissions(permissions);
            tokenService.refreshToken(loginUser);
        }
        AjaxResult ajax = AjaxResult.success();
        ajax.put("user", user);
        ajax.put("roles", roles);
        ajax.put("permissions", permissions);
        ajax.put("pwdChrtype", getSysAccountChrtype());
        ajax.put("isDefaultModifyPwd", initPasswordIsModify(user.getPwdUpdateDate()));
        ajax.put("isPasswordExpired", passwordIsExpiration(user.getPwdUpdateDate()));
        return ajax;
    }

    /**
     * 获取路由信息
     * 
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public AjaxResult getRouters()
    {
        Long userId = SecurityUtils.getUserId();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return AjaxResult.success(menuService.buildMenus(menus));
    }

    // 获取用户密码自定义配置规则
    public String getSysAccountChrtype()
    {
        return Convert.toStr(configService.selectConfigByKey("sys.account.chrtype"), "0");
    }

    // 检查初始密码是否提醒修改
    public boolean initPasswordIsModify(Date pwdUpdateDate)
    {
        Integer initPasswordModify = Convert.toInt(configService.selectConfigByKey("sys.account.initPasswordModify"));
        return initPasswordModify != null && initPasswordModify == 1 && pwdUpdateDate == null;
    }

    // 检查密码是否过期
    public boolean passwordIsExpiration(Date pwdUpdateDate)
    {
        Integer passwordValidateDays = Convert.toInt(configService.selectConfigByKey("sys.account.passwordValidateDays"));
        if (passwordValidateDays != null && passwordValidateDays > 0)
        {
            if (StringUtils.isNull(pwdUpdateDate))
            {
                // 如果从未修改过初始密码，直接提醒过期
                return true;
            }
            Date nowDate = DateUtils.getNowDate();
            return DateUtils.differentDaysByMillisecond(nowDate, pwdUpdateDate) > passwordValidateDays;
        }
        return false;
    }
}
