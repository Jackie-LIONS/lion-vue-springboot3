package com.lion.messagecenter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 个推配置
 *
 * <p>当前先保持与 qnyz 相同的配置分层，后续如果你确认要接真实个推账号，
 * 只需要在 handler 中把 SDK 调用打开即可。</p>
 *
 * @author ruoyi
 */
@Configuration
@ConfigurationProperties(prefix = "message-center.getui")
public class GetuiProperties
{
    private boolean enabled;

    private String appId;

    private String appKey;

    private String masterSecret;

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public String getAppId()
    {
        return appId;
    }

    public void setAppId(String appId)
    {
        this.appId = appId;
    }

    public String getAppKey()
    {
        return appKey;
    }

    public void setAppKey(String appKey)
    {
        this.appKey = appKey;
    }

    public String getMasterSecret()
    {
        return masterSecret;
    }

    public void setMasterSecret(String masterSecret)
    {
        this.masterSecret = masterSecret;
    }
}
