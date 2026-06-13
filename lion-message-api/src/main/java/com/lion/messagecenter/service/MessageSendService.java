package com.lion.messagecenter.service;

import com.lion.messagecenter.model.AppPushMessage;
import com.lion.messagecenter.model.CenterMessage;
import com.lion.messagecenter.model.EmailMessage;
import com.lion.messagecenter.model.MessagePacket;
import com.lion.messagecenter.model.SmsMessage;
import com.lion.messagecenter.model.WxSubscribeMessage;
import com.lion.messagecenter.support.MessageSendBuilder;

/**
 * 消息发送服务
 *
 * @author ruoyi
 */
public interface MessageSendService
{
    /**
     * 返回业务侧统一消息组装器。
     *
     * <p>这样业务模块可以统一写成：
     * {@code messageSendService.builder().center(...).smsIf(...).send()}</p>
     */
    default MessageSendBuilder builder()
    {
        return new MessageSendBuilder(this);
    }

    void send(MessagePacket packet);

    void sendCenter(CenterMessage centerMessage);

    void sendSms(SmsMessage smsMessage);

    void sendEmail(EmailMessage emailMessage);

    void sendApp(AppPushMessage appPushMessage);

    void sendWx(WxSubscribeMessage wxSubscribeMessage);
}
