package com.lion.messagecenter.listener;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import com.lion.messagecenter.constant.MessageQueueConstants;
import com.lion.messagecenter.handler.sms.SmsMessageHandler;
import com.lion.messagecenter.model.SmsMessage;

@Component
@RabbitListener(queues = MessageQueueConstants.SMS_QUEUE)
public class SmsReceiveListener
{
    private static final Logger log = LoggerFactory.getLogger(SmsReceiveListener.class);

    private final List<SmsMessageHandler> handlerList;

    public SmsReceiveListener(List<SmsMessageHandler> handlerList)
    {
        this.handlerList = handlerList;
    }

    @RabbitHandler
    public void receive(SmsMessage smsMessage)
    {
        if (smsMessage == null || handlerList == null || handlerList.isEmpty())
        {
            log.error("短信监听器未找到可用处理器或消息为空");
            return;
        }
        handlerList.get(0).execute(smsMessage);
    }
}
