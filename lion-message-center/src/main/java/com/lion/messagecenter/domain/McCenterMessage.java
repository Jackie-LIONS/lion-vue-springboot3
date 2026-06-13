package com.lion.messagecenter.domain;

import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.lion.common.core.domain.BaseEntity;

/**
 * 站内消息记录对象 mc_center_message
 *
 * @author ruoyi
 */
public class McCenterMessage extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long messageId;

    private String moduleType;

    private String subModuleType;

    private String referenceId;

    private String title;

    private String content;

    private Long senderId;

    private String senderName;

    private Long receiverId;

    private String jumpType;

    private String jumpUrl;

    private String jumpParam;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;

    private String readFlag;

    private String deleteFlag;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date readTime;

    public Long getMessageId()
    {
        return messageId;
    }

    public void setMessageId(Long messageId)
    {
        this.messageId = messageId;
    }

    public String getModuleType()
    {
        return moduleType;
    }

    public void setModuleType(String moduleType)
    {
        this.moduleType = moduleType;
    }

    public String getSubModuleType()
    {
        return subModuleType;
    }

    public void setSubModuleType(String subModuleType)
    {
        this.subModuleType = subModuleType;
    }

    public String getReferenceId()
    {
        return referenceId;
    }

    public void setReferenceId(String referenceId)
    {
        this.referenceId = referenceId;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    public Long getSenderId()
    {
        return senderId;
    }

    public void setSenderId(Long senderId)
    {
        this.senderId = senderId;
    }

    public String getSenderName()
    {
        return senderName;
    }

    public void setSenderName(String senderName)
    {
        this.senderName = senderName;
    }

    public Long getReceiverId()
    {
        return receiverId;
    }

    public void setReceiverId(Long receiverId)
    {
        this.receiverId = receiverId;
    }

    public String getJumpType()
    {
        return jumpType;
    }

    public void setJumpType(String jumpType)
    {
        this.jumpType = jumpType;
    }

    public String getJumpUrl()
    {
        return jumpUrl;
    }

    public void setJumpUrl(String jumpUrl)
    {
        this.jumpUrl = jumpUrl;
    }

    public String getJumpParam()
    {
        return jumpParam;
    }

    public void setJumpParam(String jumpParam)
    {
        this.jumpParam = jumpParam;
    }

    public Date getSendTime()
    {
        return sendTime;
    }

    public void setSendTime(Date sendTime)
    {
        this.sendTime = sendTime;
    }

    public String getReadFlag()
    {
        return readFlag;
    }

    public void setReadFlag(String readFlag)
    {
        this.readFlag = readFlag;
    }

    public String getDeleteFlag()
    {
        return deleteFlag;
    }

    public void setDeleteFlag(String deleteFlag)
    {
        this.deleteFlag = deleteFlag;
    }

    public Date getReadTime()
    {
        return readTime;
    }

    public void setReadTime(Date readTime)
    {
        this.readTime = readTime;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("messageId", getMessageId())
            .append("moduleType", getModuleType())
            .append("subModuleType", getSubModuleType())
            .append("referenceId", getReferenceId())
            .append("title", getTitle())
            .append("content", getContent())
            .append("senderId", getSenderId())
            .append("senderName", getSenderName())
            .append("receiverId", getReceiverId())
            .append("jumpType", getJumpType())
            .append("jumpUrl", getJumpUrl())
            .append("jumpParam", getJumpParam())
            .append("sendTime", getSendTime())
            .append("readFlag", getReadFlag())
            .append("deleteFlag", getDeleteFlag())
            .append("readTime", getReadTime())
            .toString();
    }
}
