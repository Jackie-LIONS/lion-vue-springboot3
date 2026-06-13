package com.lion.messagecenter.listener;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import com.lion.messagecenter.constant.MessageQueueConstants;
import com.lion.messagecenter.handler.center.CenterMessageHandler;
import com.lion.messagecenter.model.CenterMessage;

/**
 * 站内消息监听器
 *
 * @author ruoyi
 */
@Component
@RabbitListener(queues = MessageQueueConstants.CENTER_QUEUE)
public class CenterMessageReceiveListener
{
    private static final Logger log = LoggerFactory.getLogger(CenterMessageReceiveListener.class);

    private final List<CenterMessageHandler> handlerList;

    public CenterMessageReceiveListener(List<CenterMessageHandler> handlerList)
    {
        this.handlerList = handlerList;
    }

    @RabbitHandler
    public void receive(CenterMessage centerMessage)
    {
        if (centerMessage == null || handlerList == null || handlerList.isEmpty())
        {
            log.error("站内消息监听器未找到可用处理器或消息为空");
            return;
        }
        handlerList.get(0).execute(centerMessage);
    }
}
