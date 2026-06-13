package com.lion.messagecenter.service;

import com.lion.messagecenter.domain.AuditApprovedEventBody;

/**
 * 消息中心业务事件示例服务
 *
 * @author ruoyi
 */
public interface MessageCenterDemoEventService
{
    void sendAuditApprovedEvent(AuditApprovedEventBody eventBody, Long senderId, String senderName);
}
