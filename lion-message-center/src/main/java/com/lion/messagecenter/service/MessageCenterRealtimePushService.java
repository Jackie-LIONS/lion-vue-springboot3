package com.lion.messagecenter.service;

import com.lion.messagecenter.model.CenterMessage;

/**
 * 消息中心实时推送服务。
 */
public interface MessageCenterRealtimePushService
{
    /**
     * 将新站内消息实时推送给在线接收人。
     *
     * @param message 站内消息模板
     */
    void pushCenterMessage(CenterMessage message);
}
