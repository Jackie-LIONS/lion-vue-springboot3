package com.lion.common.core.domain.model;

import java.util.Map;

/**
 * 微信小程序订阅消息发送参数
 *
 * <p>该模型主要给后续业务服务复用，当前不直接暴露公开接口。</p>
 *
 * @author ruoyi
 */
public class WxMiniappSubscribeMessageBody
{
    /**
     * 小程序 appId，多小程序时用于切换 SDK 实例
     */
    private String appId;

    /**
     * 接收消息的 openId
     */
    private String toUser;

    /**
     * 模板 ID，不传时尝试走配置里的默认模板
     */
    private String templateId;

    /**
     * 点击消息卡片后跳转页面
     */
    private String page;

    /**
     * 模板参数，key 为 thing1、time2 等模板字段名
     */
    private Map<String, String> data;

    /**
     * 跳转小程序版本：developer/trial/formal
     */
    private String miniprogramState;

    /**
     * 语言类型：zh_CN/en_US/zh_HK/zh_TW
     */
    private String lang;

    public String getAppId()
    {
        return appId;
    }

    public void setAppId(String appId)
    {
        this.appId = appId;
    }

    public String getToUser()
    {
        return toUser;
    }

    public void setToUser(String toUser)
    {
        this.toUser = toUser;
    }

    public String getTemplateId()
    {
        return templateId;
    }

    public void setTemplateId(String templateId)
    {
        this.templateId = templateId;
    }

    public String getPage()
    {
        return page;
    }

    public void setPage(String page)
    {
        this.page = page;
    }

    public Map<String, String> getData()
    {
        return data;
    }

    public void setData(Map<String, String> data)
    {
        this.data = data;
    }

    public String getMiniprogramState()
    {
        return miniprogramState;
    }

    public void setMiniprogramState(String miniprogramState)
    {
        this.miniprogramState = miniprogramState;
    }

    public String getLang()
    {
        return lang;
    }

    public void setLang(String lang)
    {
        this.lang = lang;
    }
}
