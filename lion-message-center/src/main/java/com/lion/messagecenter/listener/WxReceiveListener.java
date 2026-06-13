package com.lion.messagecenter.listener;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import com.lion.messagecenter.constant.MessageQueueConstants;
import com.lion.messagecenter.handler.wx.WxMessageHandler;
import com.lion.messagecenter.model.WxSubscribeMessage;

@Component
@RabbitListener(queues = MessageQueueConstants.WX_QUEUE)
public class WxReceiveListener
{
    private static final Logger log = LoggerFactory.getLogger(WxReceiveListener.class);

    private final List<WxMessageHandler> handlerList;

    public WxReceiveListener(List<WxMessageHandler> handlerList)
    {
        this.handlerList = handlerList;
    }

    @RabbitHandler
    public void receive(WxSubscribeMessage wxMessage)
    {
        if (wxMessage == null || handlerList == null || handlerList.isEmpty())
        {
            log.error("微信监听器未找到可用处理器或消息为空");
            return;
        }
        handlerList.get(0).execute(wxMessage);
    }
}
