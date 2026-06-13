package com.lion.messagecenter.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import com.lion.common.utils.StringUtils;
import com.lion.messagecenter.domain.AuditApprovedEventBody;
import com.lion.messagecenter.model.AppPushMessage;
import com.lion.messagecenter.model.CenterMessage;
import com.lion.messagecenter.model.EmailMessage;
import com.lion.messagecenter.model.MessagePacket;
import com.lion.messagecenter.model.SmsMessage;
import com.lion.messagecenter.model.WxSubscribeMessage;
import com.lion.messagecenter.service.MessageCenterDemoEventService;
import com.lion.messagecenter.service.MessageSendService;

/**
 * 消息中心业务事件示例服务实现
 *
 * <p>这是一个“业务事件 -> 多通道消息”示例：
 * 业务代码只关心审核通过这个事件，把接收对象和业务数据传进来；
 * 至于需要生成站内消息、短信、邮件、个推、微信中的哪些通道，由消息中心统一组装。</p>
 *
 * @author ruoyi
 */
@Service
public class MessageCenterDemoEventServiceImpl implements MessageCenterDemoEventService
{
    private final MessageSendService messageSendService;

    public MessageCenterDemoEventServiceImpl(MessageSendService messageSendService)
    {
        this.messageSendService = messageSendService;
    }

    @Override
    public void sendAuditApprovedEvent(AuditApprovedEventBody eventBody, Long senderId, String senderName)
    {
        String title = "审核通过通知";
        String content = "您提交的【" + eventBody.getBusinessTitle() + "】已审核通过，请及时查看处理。";
        // 统一写法：
        // 业务只表达“本次事件需要哪些通道”，由 builder 负责聚合成 MessagePacket 后统一发送。
        messageSendService.builder()
            .center(CenterMessage.builder("audit", "approved")
                .setReferenceId(eventBody.getBusinessId())
                .setParam(title, content)
                .setSender(senderId, senderName)
                .setJump("h5", "/business/detail", "{\"businessId\":\"" + eventBody.getBusinessId() + "\"}")
                .setReceiverIds(new Long[] { eventBody.getReceiverUserId() })
                .build())
            .smsIf(StringUtils.isNotEmpty(eventBody.getMobile()), () -> SmsMessage.builder(eventBody.getMobile(), buildCommonParams(title, content, eventBody))
                .setBizType("auditApproved")
                .setTemplateName("auditApproved")
                .build())
            .emailIf(StringUtils.isNotEmpty(eventBody.getEmail()), () -> EmailMessage.builder(eventBody.getEmail(), buildCommonParams(title, content, eventBody), "notice")
                .build())
            .appIf(StringUtils.isNotEmpty(eventBody.getAppClientId()), () -> AppPushMessage.builder(title, content)
                .setType("audit", "approved", eventBody.getBusinessId())
                .setJump("app", "/pages/business/detail", "{\"businessId\":\"" + eventBody.getBusinessId() + "\"}")
                .setClient(eventBody.getAppClientId())
                .build())
            .wxIf(StringUtils.isNotEmpty(eventBody.getWxOpenId()) && StringUtils.isNotEmpty(eventBody.getWxAppId()),
                () -> WxSubscribeMessage.builder(eventBody.getWxOpenId(), buildWxParams(eventBody), eventBody.getWxTemplateId(), eventBody.getWxAppId())
                    .setPage(StringUtils.isEmpty(eventBody.getWxPage()) ? "pages/business/detail?id=" + eventBody.getBusinessId() : eventBody.getWxPage())
                    .build())
            .send();
    }

    private Map<String, String> buildCommonParams(String title, String content, AuditApprovedEventBody eventBody)
    {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("title", title);
        params.put("content", content);
        params.put("businessId", eventBody.getBusinessId());
        params.put("businessTitle", eventBody.getBusinessTitle());
        return params;
    }

    private Map<String, String> buildWxParams(AuditApprovedEventBody eventBody)
    {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("thing1", eventBody.getBusinessTitle());
        params.put("thing2", "审核通过");
        params.put("character_string3", eventBody.getBusinessId());
        return params;
    }
}
