package com.lion.messagecenter.model;

import java.util.Collections;
import java.util.List;

/**
 * APP 个推消息模板
 *
 * @author ruoyi
 */
public class AppPushMessage extends BaseMessage
{
    private static final long serialVersionUID = 1L;

    private String title;

    private String content;

    private String moduleType;

    private String subModuleType;

    private String referenceId;

    private String jumpType;

    private String jumpUrl;

    private String jumpParam;

    public static Builder builder(String title, String content)
    {
        return new Builder(title, content);
    }

    public String getTitle()
    {
        return title;
    }

    public String getContent()
    {
        return content;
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
        private final AppPushMessage message = new AppPushMessage();

        public Builder(String title, String content)
        {
            message.title = title;
            message.content = content;
        }

        public Builder setType(String moduleType, String subModuleType, String referenceId)
        {
            message.moduleType = moduleType;
            message.subModuleType = subModuleType;
            message.referenceId = referenceId;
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

        public Builder groupPush()
        {
            message.groupPush = true;
            return this;
        }

        public AppPushMessage build()
        {
            return message;
        }
    }
}
