package com.lion.messagecenter.model;

import java.io.Serializable;
import java.util.List;

/**
 * 通道消息基类
 *
 * @author ruoyi
 */
public class BaseMessage implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 推送对象集合 */
    protected List<String> clientList;

    /** 是否群推 */
    protected boolean groupPush;

    public List<String> getClientList()
    {
        return clientList;
    }

    public boolean isGroupPush()
    {
        return groupPush;
    }
}
