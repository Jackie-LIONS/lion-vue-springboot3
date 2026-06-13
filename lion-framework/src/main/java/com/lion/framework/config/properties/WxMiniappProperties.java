package com.lion.framework.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import com.lion.common.utils.StringUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * 微信小程序配置
 *
 * <p>为了兼容之前已经接入的单小程序配置，这里同时支持两种写法：</p>
 * <p>1. 老写法：wx.miniapp.appId / wx.miniapp.secret</p>
 * <p>2. 新写法：wx.miniapp.configs[0].appId / secret / token / aesKey ...</p>
 * <p>业务代码统一走 configs 读取，便于后续扩展多小程序、订阅消息模板等能力。</p>
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "wx.miniapp")
public class WxMiniappProperties
{
    /**
     * 兼容旧版的单小程序 appId
     */
    private String appId;

    /**
     * 兼容旧版的单小程序 secret
     */
    private String secret;

    /**
     * qnyz 风格的小程序配置集合
     */
    private List<Config> configs = new ArrayList<>();

    public String getAppId()
    {
        return appId;
    }

    public void setAppId(String appId)
    {
        this.appId = appId;
    }

    public String getSecret()
    {
        return secret;
    }

    public void setSecret(String secret)
    {
        this.secret = secret;
    }

    public List<Config> getConfigs()
    {
        if ((configs == null || configs.isEmpty()) && StringUtils.isNotEmpty(appId))
        {
            Config config = new Config();
            config.setAppId(appId);
            config.setSecret(secret);
            configs = new ArrayList<>();
            configs.add(config);
        }
        return configs;
    }

    public void setConfigs(List<Config> configs)
    {
        this.configs = configs;
    }

    /**
     * 获取默认小程序配置
     */
    public Config getDefaultConfig()
    {
        List<Config> configList = getConfigs();
        return (configList == null || configList.isEmpty()) ? null : configList.get(0);
    }

    /**
     * 按 appId 查找配置，未传 appId 时返回默认配置
     */
    public Config getConfig(String targetAppId)
    {
        List<Config> configList = getConfigs();
        if (configList == null || configList.isEmpty())
        {
            return null;
        }
        if (StringUtils.isEmpty(targetAppId))
        {
            return configList.get(0);
        }
        for (Config config : configList)
        {
            if (targetAppId.equals(config.getAppId()))
            {
                return config;
            }
        }
        return null;
    }

    public static class Config
    {
        /**
         * 微信小程序 appId
         */
        private String appId;

        /**
         * 微信小程序 secret
         */
        private String secret;

        /**
         * 微信消息服务器 token
         */
        private String token;

        /**
         * 微信消息服务器 EncodingAESKey
         */
        private String aesKey;

        /**
         * 微信消息格式，常用 JSON
         */
        private String msgDataFormat;

        /**
         * 云函数环境
         */
        private String env;

        /**
         * 默认订阅消息模板 ID
         */
        private String msgTemplateId;

        public String getAppId()
        {
            return appId;
        }

        public void setAppId(String appId)
        {
            this.appId = appId;
        }

        public String getSecret()
        {
            return secret;
        }

        public void setSecret(String secret)
        {
            this.secret = secret;
        }

        public String getToken()
        {
            return token;
        }

        public void setToken(String token)
        {
            this.token = token;
        }

        public String getAesKey()
        {
            return aesKey;
        }

        public void setAesKey(String aesKey)
        {
            this.aesKey = aesKey;
        }

        public String getMsgDataFormat()
        {
            return msgDataFormat;
        }

        public void setMsgDataFormat(String msgDataFormat)
        {
            this.msgDataFormat = msgDataFormat;
        }

        public String getEnv()
        {
            return env;
        }

        public void setEnv(String env)
        {
            this.env = env;
        }

        public String getMsgTemplateId()
        {
            return msgTemplateId;
        }

        public void setMsgTemplateId(String msgTemplateId)
        {
            this.msgTemplateId = msgTemplateId;
        }
    }
}
