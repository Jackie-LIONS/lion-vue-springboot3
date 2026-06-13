package com.lion.messagecenter.handler.wx;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.lion.common.core.domain.model.WxMiniappSubscribeMessageBody;
import com.lion.framework.web.service.WxMiniappSdkService;
import com.lion.messagecenter.model.WxSubscribeMessage;

/**
 * 微信订阅消息处理器
 *
 * <p>该 handler 直接复用之前已经接好的 `WxMiniappSdkService`，
 * 把消息中心的多通道架构和微信小程序 SDK 能力连接起来。</p>
 *
 * @author ruoyi
 */
@Component
public class WxSubscribeMessageHandler implements WxMessageHandler
{
    private static final Logger log = LoggerFactory.getLogger(WxSubscribeMessageHandler.class);

    private final WxMiniappSdkService wxMiniappSdkService;

    public WxSubscribeMessageHandler(WxMiniappSdkService wxMiniappSdkService)
    {
        this.wxMiniappSdkService = wxMiniappSdkService;
    }

    @Override
    public boolean process(WxSubscribeMessage wxMessage)
    {
        if (wxMessage == null || wxMessage.getClientList() == null || wxMessage.getClientList().isEmpty())
        {
            return false;
        }

        for (String openId : wxMessage.getClientList())
        {
            WxMiniappSubscribeMessageBody body = new WxMiniappSubscribeMessageBody();
            body.setAppId(wxMessage.getAppId());
            body.setToUser(openId);
            body.setTemplateId(wxMessage.getTemplateId());
            body.setPage(wxMessage.getPage());
            body.setData(buildSubscribeData(wxMessage.getParams()));
            wxMiniappSdkService.sendSubscribeMessage(body);
        }
        return true;
    }

    private Map<String, String> buildSubscribeData(Map<String, String> params)
    {
        return params;
    }

    @Override
    public void fail(WxSubscribeMessage wxMessage)
    {
        log.error("微信订阅消息发送失败: {}", wxMessage);
    }
}
