package com.lion.messagecenter.domain;

import java.io.Serial;
import java.io.Serializable;

/**
 * 发送给前端消息中心的实时事件。
 *
 * <p>这里故意只推送轻量事件，不直接把完整列表塞给前端。
 * 前端收到事件后再调用既有接口刷新，能同时保证实时性和数据一致性。</p>
 */
public class CenterMessageWsEvent implements Serializable
{
    @Serial
    private static final long serialVersionUID = 1L;

    private String type;

    private String moduleType;

    private String subModuleType;

    private String referenceId;

    private String title;

    private long timestamp;

    public static CenterMessageWsEvent from(String type, String moduleType, String subModuleType, String referenceId, String title)
    {
        CenterMessageWsEvent event = new CenterMessageWsEvent();
        event.setType(type);
        event.setModuleType(moduleType);
        event.setSubModuleType(subModuleType);
        event.setReferenceId(referenceId);
        event.setTitle(title);
        event.setTimestamp(System.currentTimeMillis());
        return event;
    }

    public String getType()
    {
        return type;
    }

    public void setType(String type)
    {
        this.type = type;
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

    public long getTimestamp()
    {
        return timestamp;
    }

    public void setTimestamp(long timestamp)
    {
        this.timestamp = timestamp;
    }
}
