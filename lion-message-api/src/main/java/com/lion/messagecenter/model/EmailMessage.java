package com.lion.messagecenter.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 邮件消息模板
 *
 * @author ruoyi
 */
public class EmailMessage extends BaseMessage
{
    private static final long serialVersionUID = 1L;

    private String templateCode;

    private Map<String, String> params;

    public static Builder builder(String client, Map<String, String> params, String templateCode)
    {
        return new Builder(client, params, templateCode);
    }

    public String getTemplateCode()
    {
        return templateCode;
    }

    public Map<String, String> getParams()
    {
        return params;
    }

    public static class Builder
    {
        private final EmailMessage message = new EmailMessage();

        public Builder(String client, Map<String, String> params, String templateCode)
        {
            message.clientList = Collections.singletonList(client);
            message.params = params;
            message.templateCode = templateCode;
        }

        public Builder setClientList(List<String> clientList)
        {
            message.clientList = clientList;
            return this;
        }

        public Builder setParams(Map<String, String> params)
        {
            message.params = params;
            return this;
        }

        public Builder setTemplateCode(String templateCode)
        {
            message.templateCode = templateCode;
            return this;
        }

        public EmailMessage build()
        {
            return message;
        }
    }
}
