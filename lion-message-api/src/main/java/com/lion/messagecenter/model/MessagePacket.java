package com.lion.messagecenter.model;

/**
 * 多通道消息包
 *
 * 业务层可以在一次事件里同时组合
 * 站内消息、短信、邮件、微信、个推等多个通道，再统一交给发送服务异步投递。</p>
 *
 * @author ruoyi
 */
public class MessagePacket
{
    private CenterMessage centerMessage;

    private SmsMessage smsMessage;

    private EmailMessage emailMessage;

    private AppPushMessage appPushMessage;

    private WxSubscribeMessage wxSubscribeMessage;

    public static Builder builder()
    {
        return new Builder();
    }

    public CenterMessage getCenterMessage()
    {
        return centerMessage;
    }

    public SmsMessage getSmsMessage()
    {
        return smsMessage;
    }

    public EmailMessage getEmailMessage()
    {
        return emailMessage;
    }

    public AppPushMessage getAppPushMessage()
    {
        return appPushMessage;
    }

    public WxSubscribeMessage getWxSubscribeMessage()
    {
        return wxSubscribeMessage;
    }

    public static class Builder
    {
        private final MessagePacket packet = new MessagePacket();

        public Builder setCenterMsg(CenterMessage centerMessage)
        {
            packet.centerMessage = centerMessage;
            return this;
        }

        public Builder setSms(SmsMessage smsMessage)
        {
            packet.smsMessage = smsMessage;
            return this;
        }

        public Builder setEmail(EmailMessage emailMessage)
        {
            packet.emailMessage = emailMessage;
            return this;
        }

        public Builder setApp(AppPushMessage appPushMessage)
        {
            packet.appPushMessage = appPushMessage;
            return this;
        }

        public Builder setWx(WxSubscribeMessage wxSubscribeMessage)
        {
            packet.wxSubscribeMessage = wxSubscribeMessage;
            return this;
        }

        public MessagePacket build()
        {
            return packet;
        }
    }
}
