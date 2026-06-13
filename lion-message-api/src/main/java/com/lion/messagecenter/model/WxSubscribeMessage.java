package com.lion.messagecenter.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 微信订阅消息模板
 *
 * @author ruoyi
 */
public class WxSubscribeMessage extends BaseMessage
{
    private static final long serialVersionUID = 1L;

    private String appId;

    private String templateId;

    private String page;

    private Map<String, String> params;

    public static Builder builder(String client, Map<String, String> params, String templateId, String appId)
    {
        return new Builder(client, params, templateId, appId);
    }

    public String getAppId()
    {
        return appId;
    }

    public String getTemplateId()
    {
        return templateId;
    }

    public String getPage()
    {
        return page;
    }

    public Map<String, String> getParams()
    {
        return params;
    }

    public static class Builder
    {
        private final WxSubscribeMessage message = new WxSubscribeMessage();

        public Builder(String client, Map<String, String> params, String templateId, String appId)
        {
            message.clientList = Collections.singletonList(client);
            message.params = params;
            message.templateId = templateId;
            message.appId = appId;
        }

        public Builder setPage(String page)
        {
            message.page = page;
            return this;
        }

        public Builder setClientList(List<String> clientList)
        {
            message.clientList = clientList;
            return this;
        }

        public WxSubscribeMessage build()
        {
            return message;
        }
    }
}
