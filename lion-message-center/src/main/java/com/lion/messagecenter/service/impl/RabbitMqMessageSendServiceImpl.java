package com.lion.messagecenter.service.impl;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import com.lion.messagecenter.constant.MessageQueueConstants;
import com.lion.messagecenter.model.AppPushMessage;
import com.lion.messagecenter.model.CenterMessage;
import com.lion.messagecenter.model.EmailMessage;
import com.lion.messagecenter.model.MessagePacket;
import com.lion.messagecenter.model.SmsMessage;
import com.lion.messagecenter.model.WxSubscribeMessage;
import com.lion.messagecenter.service.MessageSendService;

/**
 * 基于 RabbitMQ 的消息发送服务
 *
 * <p>关键思路与 qnyz 一致：
 * 业务层不直接调各个 handler，而是先把消息放入对应队列；
 * 具体由监听器消费后再分发给各通道 handler，实现业务与通道解耦。</p>
 *
 * @author ruoyi
 */
@Service
public class RabbitMqMessageSendServiceImpl implements MessageSendService
{
    private final RabbitTemplate rabbitTemplate;

    public RabbitMqMessageSendServiceImpl(RabbitTemplate rabbitTemplate)
    {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void send(MessagePacket packet)
    {
        if (packet == null)
        {
            return;
        }
        sendCenter(packet.getCenterMessage());
        sendSms(packet.getSmsMessage());
        sendEmail(packet.getEmailMessage());
        sendApp(packet.getAppPushMessage());
        sendWx(packet.getWxSubscribeMessage());
    }

    @Override
    public void sendCenter(CenterMessage centerMessage)
    {
        if (centerMessage != null)
        {
            rabbitTemplate.convertAndSend(MessageQueueConstants.CENTER_QUEUE, centerMessage);
        }
    }

    @Override
    public void sendSms(SmsMessage smsMessage)
    {
        if (smsMessage != null)
        {
            rabbitTemplate.convertAndSend(MessageQueueConstants.SMS_QUEUE, smsMessage);
        }
    }

    @Override
    public void sendEmail(EmailMessage emailMessage)
    {
        if (emailMessage != null)
        {
            rabbitTemplate.convertAndSend(MessageQueueConstants.EMAIL_QUEUE, emailMessage);
        }
    }

    @Override
    public void sendApp(AppPushMessage appPushMessage)
    {
        if (appPushMessage != null)
        {
            rabbitTemplate.convertAndSend(MessageQueueConstants.APP_PUSH_QUEUE, appPushMessage);
        }
    }

    @Override
    public void sendWx(WxSubscribeMessage wxSubscribeMessage)
    {
        if (wxSubscribeMessage != null)
        {
            rabbitTemplate.convertAndSend(MessageQueueConstants.WX_QUEUE, wxSubscribeMessage);
        }
    }
}
