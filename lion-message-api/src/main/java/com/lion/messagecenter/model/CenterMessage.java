package com.lion.messagecenter.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 站内消息模板
 *
 * <p>与 qnyz 的 `MemGlobalMessage` 一样，它表达的是“待投递的消息模板”，
 * 并不是数据库实体。真正落库时会按接收人拆成多条消息记录。</p>
 *
 * @author ruoyi
 */
public class CenterMessage extends BaseMessage
{
    private static final long serialVersionUID = 1L;

    private String moduleType;

    private String subModuleType;

    private String referenceId;

    private String title;

    private String content;

    private Long senderId;

    private String senderName;

    private String jumpType;

    private String jumpUrl;

    private String jumpParam;

    public static Builder builder(String moduleType, String subModuleType)
    {
        return new Builder(moduleType, subModuleType);
    }

    public String getModuleType()
    {
        return moduleType;
    }

    public String getSubModuleType()
    {
        return subModuleType;
    }

    public String getReferenceId()
    {
        return referenceId;
    }

    public String getTitle()
    {
        return title;
    }

    public String getContent()
    {
        return content;
    }

    public Long getSenderId()
    {
        return senderId;
    }

    public String getSenderName()
    {
        return senderName;
    }

    public String getJumpType()
    {
        return jumpType;
    }

    public String getJumpUrl()
    {
        return jumpUrl;
    }

    public String getJumpParam()
    {
        return jumpParam;
    }

    public static class Builder
    {
        private final CenterMessage message = new CenterMessage();

        public Builder(String moduleType, String subModuleType)
        {
            message.moduleType = moduleType;
            message.subModuleType = subModuleType;
        }

        public Builder setParam(String title, String content)
        {
            message.title = title;
            message.content = content;
            return this;
        }

        public Builder setReferenceId(String referenceId)
        {
            message.referenceId = referenceId;
            return this;
        }

        public Builder setSender(Long senderId, String senderName)
        {
            message.senderId = senderId;
            message.senderName = senderName;
            return this;
        }

        public Builder setJump(String jumpType, String jumpUrl, String jumpParam)
        {
            message.jumpType = jumpType;
            message.jumpUrl = jumpUrl;
            message.jumpParam = jumpParam;
            return this;
        }

        public Builder setClient(String client)
        {
            message.clientList = Collections.singletonList(client);
            return this;
        }

        public Builder setClientList(List<String> clientList)
        {
            message.clientList = clientList;
            return this;
        }

        public Builder setReceiverIds(Long[] receiverIds)
        {
            List<String> list = new ArrayList<>();
            if (receiverIds != null)
            {
                Arrays.stream(receiverIds).filter(id -> id != null).forEach(id -> list.add(String.valueOf(id)));
            }
            message.clientList = list;
            return this;
        }

        public Builder groupPush()
        {
            message.groupPush = true;
            return this;
        }

        public CenterMessage build()
        {
            return message;
        }
    }
}
