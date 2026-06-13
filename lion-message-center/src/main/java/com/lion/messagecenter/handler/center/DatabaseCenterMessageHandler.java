package com.lion.messagecenter.handler.center;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.lion.messagecenter.model.CenterMessage;
import com.lion.messagecenter.service.McCenterMessageService;
import com.lion.messagecenter.service.MessageCenterRealtimePushService;

/**
 * 站内消息数据库落库处理器
 *
 * @author ruoyi
 */
@Component
public class DatabaseCenterMessageHandler implements CenterMessageHandler
{
    private static final Logger log = LoggerFactory.getLogger(DatabaseCenterMessageHandler.class);

    private final McCenterMessageService centerMessageService;

    private final MessageCenterRealtimePushService messageCenterRealtimePushService;

    public DatabaseCenterMessageHandler(McCenterMessageService centerMessageService,
        MessageCenterRealtimePushService messageCenterRealtimePushService)
    {
        this.centerMessageService = centerMessageService;
        this.messageCenterRealtimePushService = messageCenterRealtimePushService;
    }

    @Override
    public boolean process(CenterMessage message)
    {
        boolean saved = centerMessageService.saveCenterMessage(message) > 0;
        if (saved)
        {
            // 先落库再推送，确保前端收到实时事件后一定能从接口里拉到最新消息。
            messageCenterRealtimePushService.pushCenterMessage(message);
        }
        return saved;
    }

    @Override
    public void fail(CenterMessage message)
    {
        log.error("站内消息落库失败: title={}, receiverCount={}",
            message == null ? null : message.getTitle(),
            message == null || message.getClientList() == null ? 0 : message.getClientList().size());
    }
}
