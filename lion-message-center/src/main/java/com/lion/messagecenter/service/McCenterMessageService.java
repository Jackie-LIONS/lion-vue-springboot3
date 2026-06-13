package com.lion.messagecenter.service;

import java.util.List;
import java.util.Map;
import com.lion.messagecenter.domain.McCenterMessage;
import com.lion.messagecenter.model.CenterMessage;

/**
 * 站内消息服务
 *
 * @author ruoyi
 */
public interface McCenterMessageService
{
    List<McCenterMessage> selectMessageList(McCenterMessage message, Long receiverId);

    McCenterMessage selectMessageById(Long messageId, Long receiverId);

    List<McCenterMessage> selectTopMessageList(Long receiverId, int limit);

    Map<String, Long> selectUnreadCount(Long receiverId);

    int readMessage(Long messageId, Long receiverId);

    int readAllMessage(Long receiverId, String moduleType);

    int ignoreMessage(Long messageId, Long receiverId);

    int deleteMessageByIds(Long[] messageIds, Long receiverId);

    int saveCenterMessage(CenterMessage centerMessage);
}
