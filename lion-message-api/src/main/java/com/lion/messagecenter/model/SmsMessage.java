package com.lion.messagecenter.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 短信消息模板
 *
 * @author ruoyi
 */
public class SmsMessage extends BaseMessage
{
    private static final long serialVersionUID = 1L;

    private String bizType;

    private Map<String, String> params;

    private String signName;

    private String templateName;

    private String templateCode;

    public static Builder builder(String client, Map<String, String> params)
    {
        return new Builder(client, params);
    }

    public String getBizType()
    {
        return bizType;
    }

    public Map<String, String> getParams()
    {
        return params;
    }

    public String getSignName()
    {
        return signName;
    }

    public String getTemplateName()
    {
        return templateName;
    }

    public String getTemplateCode()
    {
        return templateCode;
    }

    public static class Builder
    {
        private final SmsMessage message = new SmsMessage();

        public Builder(String client, Map<String, String> params)
        {
            message.clientList = Collections.singletonList(client);
            message.params = params;
        }

        public Builder setClientList(List<String> clientList)
        {
            message.clientList = clientList;
            return this;
        }

        public Builder setBizType(String bizType)
        {
            message.bizType = bizType;
            return this;
        }

        public Builder setTemplateName(String templateName)
        {
            message.templateName = templateName;
            return this;
        }

        public Builder setTemplateCode(String templateCode)
        {
            message.templateCode = templateCode;
            return this;
        }

        public Builder setSignName(String signName)
        {
            message.signName = signName;
            return this;
        }

        public SmsMessage build()
        {
            return message;
        }
    }
}
