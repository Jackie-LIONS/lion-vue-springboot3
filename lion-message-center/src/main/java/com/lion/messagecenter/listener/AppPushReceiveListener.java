package com.lion.messagecenter.listener;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import com.lion.messagecenter.constant.MessageQueueConstants;
import com.lion.messagecenter.handler.app.AppPushMessageHandler;
import com.lion.messagecenter.model.AppPushMessage;

@Component
@RabbitListener(queues = MessageQueueConstants.APP_PUSH_QUEUE)
public class AppPushReceiveListener
{
    private static final Logger log = LoggerFactory.getLogger(AppPushReceiveListener.class);

    private final List<AppPushMessageHandler> handlerList;

    public AppPushReceiveListener(List<AppPushMessageHandler> handlerList)
    {
        this.handlerList = handlerList;
    }

    @RabbitHandler
    public void receive(AppPushMessage appPushMessage)
    {
        if (appPushMessage == null || handlerList == null || handlerList.isEmpty())
        {
            log.error("APP 推送监听器未找到可用处理器或消息为空");
            return;
        }
        handlerList.get(0).execute(appPushMessage);
    }
}
