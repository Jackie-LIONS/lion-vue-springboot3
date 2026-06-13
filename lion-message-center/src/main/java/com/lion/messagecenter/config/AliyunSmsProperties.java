package com.lion.messagecenter.config;

import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 阿里云短信配置
 *
 * <p>字段参考 qnyz 的短信配置结构，支持“模板名称 -> 模板编码 / 签名”的映射，
 * 这样业务层发短信时只传模板名即可，不需要硬编码具体模板编码。</p>
 *
 * @author ruoyi
 */
@Configuration
@ConfigurationProperties(prefix = "message-center.sms.aliyun")
public class AliyunSmsProperties
{
    private boolean enabled;

    private String accessKey;

    private String secretKey;

    private Map<String, String> channels = new HashMap<>();

    private Map<String, String> signs = new HashMap<>();

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public String getAccessKey()
    {
        return accessKey;
    }

    public void setAccessKey(String accessKey)
    {
        this.accessKey = accessKey;
    }

    public String getSecretKey()
    {
        return secretKey;
    }

    public void setSecretKey(String secretKey)
    {
        this.secretKey = secretKey;
    }

    public Map<String, String> getChannels()
    {
        return channels;
    }

    public void setChannels(Map<String, String> channels)
    {
        this.channels = channels;
    }

    public Map<String, String> getSigns()
    {
        return signs;
    }

    public void setSigns(Map<String, String> signs)
    {
        this.signs = signs;
    }
}
