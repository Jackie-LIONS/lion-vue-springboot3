package com.lion.framework.config;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import jakarta.annotation.PostConstruct;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import com.lion.common.exception.ServiceException;
import com.lion.framework.config.properties.WxMiniappProperties;

/**
 * 微信小程序 SDK 配置中心
 *
 * 使用 WxMaDefaultConfigImpl 创建多个小程序实例，并按 appId 存到内存 Map 中。</p>
 *
 * <p>这样后续无论是登录、手机号解析，还是订阅消息发送，都可以通过统一入口拿到对应的小程序 SDK 实例。</p>
 *
 * @author ruoyi
 */
@Configuration
public class WxMiniappConfiguration
{
    private static final Map<String, WxMaService> MA_SERVICES = new HashMap<>();

    private static final Map<String, String> ENVIRONMENTS = new HashMap<>();

    @Autowired
    private WxMiniappProperties properties;

    @PostConstruct
    public void init()
    {
        List<WxMiniappProperties.Config> configs = properties.getConfigs();
        if (configs == null || configs.isEmpty())
        {
            return;
        }

        MA_SERVICES.clear();
        ENVIRONMENTS.clear();
        for (WxMiniappProperties.Config item : configs)
        {
            if (item == null || item.getAppId() == null || item.getAppId().isEmpty())
            {
                continue;
            }

            WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
            config.setAppid(item.getAppId());
            config.setSecret(item.getSecret());
            config.setToken(item.getToken());
            config.setAesKey(item.getAesKey());
            config.setMsgDataFormat(item.getMsgDataFormat());

            WxMaService service = new WxMaServiceImpl();
            service.setWxMaConfig(config);
            MA_SERVICES.put(item.getAppId(), service);
            ENVIRONMENTS.put(item.getAppId(), item.getEnv());
        }
    }

    /**
     * 获取指定 appId 的小程序 SDK 服务
     */
    public static WxMaService getMaService(String appId)
    {
        WxMaService service = MA_SERVICES.get(appId);
        if (service == null)
        {
            throw new ServiceException("未找到对应 appId 的微信小程序配置：" + appId);
        }
        return service;
    }

    /**
     * 获取默认小程序 SDK 服务
     */
    public static WxMaService getDefaultMaService()
    {
        if (MA_SERVICES.isEmpty())
        {
            throw new ServiceException("未配置微信小程序 SDK，请先完善 wx.miniapp.configs");
        }
        return MA_SERVICES.values().iterator().next();
    }

    public static String getEnvironment(String appId)
    {
        return ENVIRONMENTS.get(appId);
    }
}
