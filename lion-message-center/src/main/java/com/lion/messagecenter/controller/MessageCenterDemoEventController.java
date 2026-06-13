package com.lion.messagecenter.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.lion.common.annotation.Log;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.BusinessType;
import com.lion.messagecenter.domain.AuditApprovedEventBody;
import com.lion.messagecenter.service.MessageCenterDemoEventService;

/**
 * 消息中心业务事件示例控制器
 *
 * <p>该控制器仅用于演示“业务事件如何接入消息中心”：
 * 真实业务里更推荐在对应业务 service 中直接注入 `MessageCenterDemoEventService`
 * 或 `MessageSendService`，在审核通过、支付成功等事件发生时直接调用。</p>
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/mc/event-demo")
public class MessageCenterDemoEventController extends BaseController
{
    private final MessageCenterDemoEventService demoEventService;

    public MessageCenterDemoEventController(MessageCenterDemoEventService demoEventService)
    {
        this.demoEventService = demoEventService;
    }

    @PreAuthorize("@ss.hasRole('admin')")
    @Log(title = "消息中心业务事件示例", businessType = BusinessType.INSERT)
    @PostMapping("/auditApproved")
    public AjaxResult auditApproved(@Validated @RequestBody AuditApprovedEventBody eventBody)
    {
        demoEventService.sendAuditApprovedEvent(eventBody, getUserId(), getUsername());
        return success();
    }
}
