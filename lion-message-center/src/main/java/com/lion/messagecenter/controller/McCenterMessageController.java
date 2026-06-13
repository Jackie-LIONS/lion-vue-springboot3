package com.lion.messagecenter.controller;

import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.lion.common.annotation.Log;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.enums.BusinessType;
import com.lion.messagecenter.domain.CenterMessagePushBody;
import com.lion.messagecenter.domain.McCenterMessage;
import com.lion.messagecenter.model.CenterMessage;
import com.lion.messagecenter.service.McCenterMessageService;
import com.lion.messagecenter.service.MessageSendService;

/**
 * 消息中心控制器
 *
 * <p>这组接口属于独立消息中心子模块本身，对外提供：
 * 1. 当前用户的消息列表、详情、已读、忽略、删除；
 * 2. 管理员手动投递站内消息，方便先验证 MQ + handler + 落库链路。</p>
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/mc/center")
public class McCenterMessageController extends BaseController
{
    private final McCenterMessageService centerMessageService;

    private final MessageSendService messageSendService;

    public McCenterMessageController(McCenterMessageService centerMessageService, MessageSendService messageSendService)
    {
        this.centerMessageService = centerMessageService;
        this.messageSendService = messageSendService;
    }

    @GetMapping("/list")
    public TableDataInfo list(McCenterMessage message)
    {
        startPage();
        List<McCenterMessage> list = centerMessageService.selectMessageList(message, getUserId());
        return getDataTable(list);
    }

    @GetMapping("/listTop")
    public AjaxResult listTop(@RequestParam(defaultValue = "5") int limit)
    {
        List<McCenterMessage> list = centerMessageService.selectTopMessageList(getUserId(), limit);
        Map<String, Long> unreadCount = centerMessageService.selectUnreadCount(getUserId());
        AjaxResult result = success(list);
        result.put("unreadCount", unreadCount.getOrDefault("total", 0L));
        return result;
    }

    @GetMapping("/{messageId}")
    public AjaxResult getInfo(@PathVariable Long messageId)
    {
        McCenterMessage message = centerMessageService.selectMessageById(messageId, getUserId());
        return message == null ? error("消息不存在或已被删除") : success(message);
    }

    @GetMapping("/unread/count")
    public AjaxResult unreadCount()
    {
        return success(centerMessageService.selectUnreadCount(getUserId()));
    }

    @PutMapping("/read/{messageId}")
    public AjaxResult readMessage(@PathVariable Long messageId)
    {
        return toAjax(centerMessageService.readMessage(messageId, getUserId()));
    }

    @PutMapping("/readAll")
    public AjaxResult readAll(@RequestParam(required = false) String moduleType)
    {
        return toAjax(centerMessageService.readAllMessage(getUserId(), moduleType) >= 0);
    }

    @PutMapping("/ignore/{messageId}")
    public AjaxResult ignoreMessage(@PathVariable Long messageId)
    {
        return toAjax(centerMessageService.ignoreMessage(messageId, getUserId()));
    }

    @DeleteMapping("/{messageIds}")
    public AjaxResult remove(@PathVariable Long[] messageIds)
    {
        return toAjax(centerMessageService.deleteMessageByIds(messageIds, getUserId()));
    }

    /**
     * 手动推送站内消息
     *
     * <p>关键步骤：
     * 1. Controller 负责把请求体转成消息模板对象；
     * 2. 统一交给消息发送服务投递到 RabbitMQ；
     * 3. 后续由消息中心监听器消费，再进入站内消息 handler 落库。</p>
     */
    @PreAuthorize("@ss.hasRole('admin')")
    @Log(title = "消息中心", businessType = BusinessType.INSERT)
    @PostMapping("/push")
    public AjaxResult push(@Validated @RequestBody CenterMessagePushBody body)
    {
        CenterMessage message = CenterMessage.builder(body.getModuleType(), body.getSubModuleType())
            .setParam(body.getTitle(), body.getContent())
            .setReferenceId(body.getReferenceId())
            .setSender(getUserId(), getUsername())
            .setJump(body.getJumpType(), body.getJumpUrl(), body.getJumpParam())
            .setReceiverIds(body.getReceiverIds())
            .build();
        messageSendService.sendCenter(message);
        return success();
    }
}
