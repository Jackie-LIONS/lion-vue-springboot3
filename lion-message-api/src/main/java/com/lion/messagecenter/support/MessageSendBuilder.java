package com.lion.messagecenter.support;

import java.util.function.Supplier;
import com.lion.messagecenter.model.AppPushMessage;
import com.lion.messagecenter.model.CenterMessage;
import com.lion.messagecenter.model.EmailMessage;
import com.lion.messagecenter.model.MessagePacket;
import com.lion.messagecenter.model.SmsMessage;
import com.lion.messagecenter.model.WxSubscribeMessage;
import com.lion.messagecenter.service.MessageSendService;

/**
 * 业务侧统一消息组装器。
 *
 * <p>目标是让当前项目的写法尽量接近 qnyz 的
 * {@code Message.builder().setCenterMsg(...).setWx(...).push()} 风格，
 * 但仍然保留当前项目已经存在的 {@link MessagePacket} 和 {@link MessageSendService} 分层。</p>
 *
 * <p>推荐业务侧写法：</p>
 * <pre>{@code
 * messageSendService.builder()
 *     .center(centerMessage)
 *     .smsIf(hasMobile, () -> smsMessage)
 *     .wxIf(hasWx, () -> wxMessage)
 *     .send();
 * }</pre>
 */
public class MessageSendBuilder
{
    private final MessageSendService messageSendService;

    private final MessagePacket.Builder packetBuilder = MessagePacket.builder();

    public MessageSendBuilder(MessageSendService messageSendService)
    {
        this.messageSendService = messageSendService;
    }

    public MessageSendBuilder center(CenterMessage centerMessage)
    {
        packetBuilder.setCenterMsg(centerMessage);
        return this;
    }

    public MessageSendBuilder sms(SmsMessage smsMessage)
    {
        packetBuilder.setSms(smsMessage);
        return this;
    }

    public MessageSendBuilder email(EmailMessage emailMessage)
    {
        packetBuilder.setEmail(emailMessage);
        return this;
    }

    public MessageSendBuilder app(AppPushMessage appPushMessage)
    {
        packetBuilder.setApp(appPushMessage);
        return this;
    }

    public MessageSendBuilder wx(WxSubscribeMessage wxSubscribeMessage)
    {
        packetBuilder.setWx(wxSubscribeMessage);
        return this;
    }

    public MessageSendBuilder centerIf(boolean condition, Supplier<CenterMessage> supplier)
    {
        if (condition && supplier != null)
        {
            center(supplier.get());
        }
        return this;
    }

    public MessageSendBuilder smsIf(boolean condition, Supplier<SmsMessage> supplier)
    {
        if (condition && supplier != null)
        {
            sms(supplier.get());
        }
        return this;
    }

    public MessageSendBuilder emailIf(boolean condition, Supplier<EmailMessage> supplier)
    {
        if (condition && supplier != null)
        {
            email(supplier.get());
        }
        return this;
    }

    public MessageSendBuilder appIf(boolean condition, Supplier<AppPushMessage> supplier)
    {
        if (condition && supplier != null)
        {
            app(supplier.get());
        }
        return this;
    }

    public MessageSendBuilder wxIf(boolean condition, Supplier<WxSubscribeMessage> supplier)
    {
        if (condition && supplier != null)
        {
            wx(supplier.get());
        }
        return this;
    }

    public MessagePacket build()
    {
        return packetBuilder.build();
    }

    /**
     * 统一发送当前已经组装好的多通道消息包。
     */
    public void send()
    {
        messageSendService.send(build());
    }
}
