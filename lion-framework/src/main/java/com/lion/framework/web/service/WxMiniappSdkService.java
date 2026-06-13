package com.lion.framework.web.service;

import java.util.Map;
import org.springframework.stereotype.Service;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.binarywang.wx.miniapp.bean.WxMaSubscribeMessage;
import com.lion.common.core.domain.model.WxMiniappPhoneBody;
import com.lion.common.core.domain.model.WxMiniappSubscribeMessageBody;
import com.lion.common.exception.ServiceException;
import com.lion.common.utils.StringUtils;
import com.lion.framework.config.WxMiniappConfiguration;
import com.lion.framework.config.properties.WxMiniappProperties;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 微信小程序 SDK 业务封装
 *
 * <p>该服务统一承接与 WxJava SDK 的交互，避免 Controller 和登录服务直接散落 SDK 调用逻辑。
 * 后续扩展获取手机号、发送订阅消息、生成码等能力时，都可以继续在这里追加。</p>
 *
 * @author ruoyi
 */
@Service
public class WxMiniappSdkService
{
    private final WxMiniappProperties properties;

    public WxMiniappSdkService(WxMiniappProperties properties)
    {
        this.properties = properties;
    }

    /**
     * 获取指定 appId 的小程序服务实例
     */
    public WxMaService getService(String appId)
    {
        WxMiniappProperties.Config config = properties.getConfig(appId);
        if (config == null || StringUtils.isEmpty(config.getAppId()) || StringUtils.isEmpty(config.getSecret()))
        {
            throw new ServiceException("未找到有效的微信小程序配置，请检查 wx.miniapp.configs");
        }
        return WxMiniappConfiguration.getMaService(config.getAppId());
    }

    /**
     * 解析当前请求实际使用的 appId
     */
    public String resolveAppId(String appId)
    {
        WxMiniappProperties.Config config = properties.getConfig(appId);
        if (config == null || StringUtils.isEmpty(config.getAppId()))
        {
            throw new ServiceException("未找到对应的微信小程序配置");
        }
        return config.getAppId();
    }

    /**
     * 使用 SDK 将 code 换成 session/openId/unionId
     */
    public WxMaJscode2SessionResult getSessionInfo(String appId, String code)
    {
        if (StringUtils.isEmpty(code))
        {
            throw new ServiceException("微信小程序 code 不能为空");
        }
        try
        {
            return getService(appId).getUserService().getSessionInfo(code);
        }
        catch (WxErrorException e)
        {
            throw new ServiceException("微信小程序登录失败：" + e.getError().getErrorMsg());
        }
    }

    /**
     * 获取手机号信息
     *
     * <p>优先兼容微信新手机号接口；如果前端传了 encryptedData + iv，则仍支持旧版解密方案。</p>
     *
     * <p>在当前引入的 `weixin-java-miniapp 4.6.5.B` 版本中，
     * `WxMaUserService` 已经提供了 `getPhoneNumber(code)` / `getPhoneNoInfo(code)` 这类现成方法，
     * 因此这里改为完全走 SDK，不再手写 HTTP 调 `getuserphonenumber` 接口。</p>
     */
    public WxMaPhoneNumberInfo getPhoneNumber(WxMiniappPhoneBody phoneBody)
    {
        if (phoneBody == null || StringUtils.isEmpty(phoneBody.getCode()))
        {
            throw new ServiceException("获取手机号失败，code 不能为空");
        }

        WxMaService service = getService(phoneBody.getAppId());
        try
        {
            // 方案一：兼容旧版手机号解密。
            if (StringUtils.isNotEmpty(phoneBody.getEncryptedData()) && StringUtils.isNotEmpty(phoneBody.getIv()))
            {
                WxMaJscode2SessionResult session = service.getUserService().getSessionInfo(phoneBody.getCode());
                return service.getUserService().getPhoneNoInfo(session.getSessionKey(), phoneBody.getEncryptedData(), phoneBody.getIv());
            }

            // 方案二：微信新版“动态 code 获取手机号”接口，直接走 SDK 现成方法。
            // 这样 access_token 管理、接口路径、响应解析都交给 SDK 处理，业务层不再关心微信底层细节。
            return service.getUserService().getPhoneNumber(phoneBody.getCode());
        }
        catch (WxErrorException e)
        {
            throw new ServiceException("微信手机号获取失败：" + e.getError().getErrorMsg());
        }
    }

    /**
     * 发送订阅消息
     *
     * <p>当前主要提供给业务服务直接调用，不对外开放公共匿名接口。</p>
     */
    public void sendSubscribeMessage(WxMiniappSubscribeMessageBody messageBody)
    {
        if (messageBody == null || StringUtils.isEmpty(messageBody.getToUser()))
        {
            throw new ServiceException("发送订阅消息失败，接收用户 openId 不能为空");
        }

        WxMiniappProperties.Config config = properties.getConfig(messageBody.getAppId());
        if (config == null)
        {
            throw new ServiceException("发送订阅消息失败，未找到对应小程序配置");
        }

        String templateId = StringUtils.isNotEmpty(messageBody.getTemplateId()) ? messageBody.getTemplateId() : config.getMsgTemplateId();
        if (StringUtils.isEmpty(templateId))
        {
            throw new ServiceException("发送订阅消息失败，templateId 不能为空");
        }

        WxMaSubscribeMessage subscribeMessage = WxMaSubscribeMessage.builder()
                .toUser(messageBody.getToUser())
                .templateId(templateId)
                .page(messageBody.getPage())
                .miniprogramState(messageBody.getMiniprogramState())
                .lang(messageBody.getLang())
                .build();

        if (messageBody.getData() != null)
        {
            for (Map.Entry<String, String> entry : messageBody.getData().entrySet())
            {
                subscribeMessage.addData(new WxMaSubscribeMessage.MsgData(entry.getKey(), entry.getValue()));
            }
        }

        try
        {
            getService(messageBody.getAppId()).getMsgService().sendSubscribeMsg(subscribeMessage);
        }
        catch (WxErrorException e)
        {
            throw new ServiceException("发送微信订阅消息失败：" + e.getError().getErrorMsg());
        }
    }
}
