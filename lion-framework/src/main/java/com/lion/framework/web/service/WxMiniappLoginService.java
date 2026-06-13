package com.lion.framework.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Component;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import com.lion.common.constant.Constants;
import com.lion.common.core.domain.model.LoginUser;
import com.lion.common.core.domain.model.WxMiniappLoginBody;
import com.lion.common.core.domain.model.WxMiniappLoginUser;
import com.lion.common.exception.ServiceException;
import com.lion.common.utils.StringUtils;
import com.lion.framework.manager.AsyncManager;
import com.lion.framework.manager.factory.AsyncFactory;
import com.lion.framework.security.auth.WxMiniappAuthenticationToken;

/**
 * 微信小程序登录服务
 *
 * <p>核心流程如下：
 * 1. 接收小程序前端传入的临时 code；
 * 2. 使用 WxJava SDK 调用 code2Session 接口换取 openId/unionId；
 * 3. 把微信身份交给 SpringSecurity 的自定义 Provider 做本地用户查找/自动注册；
 * 4. 认证成功后，复用若依现有 TokenService 签发系统 token。</p>
 *
 * @author ruoyi
 */
@Component
public class WxMiniappLoginService
{
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private WxMiniappSdkService wxMiniappSdkService;

    /**
     * 微信小程序登录
     */
    public String login(WxMiniappLoginBody loginBody)
    {
        String logIdentity = "wx-miniapp";
        try
        {
            if (loginBody == null || StringUtils.isEmpty(loginBody.getCode()))
            {
                throw new ServiceException("微信小程序登录 code 不能为空");
            }

            // 第 1 步：通过 WxJava SDK 调微信 code2Session，拿到 openId/unionId。
            // 这里已经切换到 qnyz 那种 SDK 托管方案，后续获取手机号、发订阅消息都可以共用同一个 SDK 实例。
            String resolvedAppId = wxMiniappSdkService.resolveAppId(loginBody.getAppId());
            WxMaJscode2SessionResult sessionResult = wxMiniappSdkService.getSessionInfo(resolvedAppId, loginBody.getCode());
            if (sessionResult == null || StringUtils.isEmpty(sessionResult.getOpenid()))
            {
                throw new ServiceException("微信小程序登录失败，未获取到 openId");
            }
            logIdentity = "wx-miniapp:" + sessionResult.getOpenid();

            // 第 2 步：把微信身份包装成自定义认证令牌，交给 Spring Security Provider 处理。
            // Provider 内部会负责查找已绑定用户、按 unionId 回填绑定、或首次自动注册本地用户。
            WxMiniappLoginUser wxUser = new WxMiniappLoginUser();
            wxUser.setAppId(resolvedAppId);
            wxUser.setOpenId(sessionResult.getOpenid());
            wxUser.setUnionId(sessionResult.getUnionid());
            wxUser.setNickName(loginBody.getNickName());
            wxUser.setAvatar(loginBody.getAvatar());

            WxMiniappAuthenticationToken authenticationToken = new WxMiniappAuthenticationToken(wxUser);
            WxMiniappAuthenticationToken authenticated =
                    (WxMiniappAuthenticationToken) authenticationManager.authenticate(authenticationToken);

            // 第 3 步：认证成功后直接复用若依既有的 LoginUser + TokenService 体系。
            LoginUser loginUser = (LoginUser) authenticated.getPrincipal();
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(logIdentity, Constants.LOGIN_SUCCESS, "微信小程序登录成功"));
            return tokenService.createToken(loginUser);
        }
        catch (ServiceException e)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(logIdentity, Constants.LOGIN_FAIL, e.getMessage()));
            throw e;
        }
        catch (RuntimeException e)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(logIdentity, Constants.LOGIN_FAIL, "微信小程序登录失败"));
            throw e;
        }
    }
}
