package com.lion.messagecenter.constant;

/**
 * 消息中心 MQ 队列常量
 *
 * <p>`MqQueueConstant`，统一使用 `ruoyi_` 前缀，
 * 便于后续继续扩展短信、邮件、站内消息、微信、个推等多通道消息。</p>
 *
 * @author ruoyi
 */
public interface MessageQueueConstants
{
    String PREFIX = "ruoyi_";

    /** 站内消息队列 */
    String CENTER_QUEUE = PREFIX + "message_center_queue";

    /** 短信队列 */
    String SMS_QUEUE = PREFIX + "message_sms_queue";

    /** 邮件队列 */
    String EMAIL_QUEUE = PREFIX + "message_email_queue";

    /** 个推 APP 推送队列 */
    String APP_PUSH_QUEUE = PREFIX + "message_app_push_queue";

    /** 微信订阅消息队列 */
    String WX_QUEUE = PREFIX + "message_wx_queue";
}
