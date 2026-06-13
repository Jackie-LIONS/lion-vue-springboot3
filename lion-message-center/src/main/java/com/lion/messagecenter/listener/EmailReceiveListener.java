package com.lion.messagecenter.listener;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import com.lion.messagecenter.constant.MessageQueueConstants;
import com.lion.messagecenter.handler.email.EmailMessageHandler;
import com.lion.messagecenter.model.EmailMessage;

@Component
@RabbitListener(queues = MessageQueueConstants.EMAIL_QUEUE)
public class EmailReceiveListener
{
    private static final Logger log = LoggerFactory.getLogger(EmailReceiveListener.class);

    private final List<EmailMessageHandler> handlerList;

    public EmailReceiveListener(List<EmailMessageHandler> handlerList)
    {
        this.handlerList = handlerList;
    }

    @RabbitHandler
    public void receive(EmailMessage emailMessage)
    {
        if (emailMessage == null || handlerList == null || handlerList.isEmpty())
        {
            log.error("邮件监听器未找到可用处理器或消息为空");
            return;
        }
        handlerList.get(0).execute(emailMessage);
    }
}
