package com.lion.messagecenter.service.impl;

import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import com.lion.common.utils.StringUtils;
import com.lion.framework.websocket.core.StompQueueDestinationUtils;
import com.lion.messagecenter.domain.CenterMessageWsEvent;
import com.lion.messagecenter.model.CenterMessage;
import com.lion.messagecenter.service.MessageCenterRealtimePushService;

/**
 * 基于 STOMP 的消息中心实时推送实现。
 */
@Service
public class MessageCenterStompPushServiceImpl implements MessageCenterRealtimePushService
{
    private static final String MODULE = "message-center";

    private final SimpMessagingTemplate messagingTemplate;

    public MessageCenterStompPushServiceImpl(SimpMessagingTemplate messagingTemplate)
    {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void pushCenterMessage(CenterMessage message)
    {
        if (message == null || message.getClientList() == null || message.getClientList().isEmpty())
        {
            return;
        }

        CenterMessageWsEvent event = CenterMessageWsEvent.from(
            "center_message_new",
            message.getModuleType(),
            message.getSubModuleType(),
            message.getReferenceId(),
            message.getTitle()
        );

        // 去重后逐个用户单播，避免一条群发消息在前端收到多次重复事件。
        Set<String> receiverIds = new LinkedHashSet<>(message.getClientList());
        for (String receiverId : receiverIds)
        {
            if (StringUtils.isNotEmpty(receiverId))
            {
                // 统一走 /queue/{module}.{userId} 命名，后续其他模块只需替换 module 即可复用。
                messagingTemplate.convertAndSend(StompQueueDestinationUtils.buildUserQueue(MODULE, receiverId), event);
            }
        }
    }
}
