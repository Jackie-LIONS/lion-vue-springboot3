package com.lion.messagecenter.config;

import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 邮件模板配置
 *
 * @author ruoyi
 */
@Configuration
@ConfigurationProperties(prefix = "message-center.email")
public class MessageCenterEmailProperties
{
    private String subject = "系统通知";

    private Map<String, String> templates = new HashMap<>();

    public String getSubject()
    {
        return subject;
    }

    public void setSubject(String subject)
    {
        this.subject = subject;
    }

    public Map<String, String> getTemplates()
    {
        return templates;
    }

    public void setTemplates(Map<String, String> templates)
    {
        this.templates = templates;
    }
}
