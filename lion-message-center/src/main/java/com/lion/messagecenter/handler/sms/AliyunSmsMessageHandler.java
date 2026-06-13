package com.lion.messagecenter.handler.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.lion.common.utils.StringUtils;
import com.lion.messagecenter.config.AliyunSmsProperties;
import com.lion.messagecenter.model.SmsMessage;

/**
 * 阿里云短信处理器
 *
 * <p>实现方式沿用 qnyz 的短信 handler 思路：
 * 根据模板名从配置中找到签名和模板编码，再调用阿里云短信 SDK 发送。</p>
 *
 * @author ruoyi
 */
@Component
@ConditionalOnProperty(prefix = "message-center.sms.aliyun", name = "enabled", havingValue = "true")
public class AliyunSmsMessageHandler implements SmsMessageHandler
{
    private static final Logger log = LoggerFactory.getLogger(AliyunSmsMessageHandler.class);

    private static final String PRODUCT = "Dysmsapi";

    private static final String DOMAIN = "dysmsapi.aliyuncs.com";

    private static final String REGION = "cn-hangzhou";

    private final AliyunSmsProperties smsProperties;

    public AliyunSmsMessageHandler(AliyunSmsProperties smsProperties)
    {
        this.smsProperties = smsProperties;
    }

    @Override
    public boolean process(SmsMessage smsMessage)
    {
        if (smsMessage == null || smsMessage.getClientList() == null || smsMessage.getClientList().isEmpty())
        {
            return false;
        }
        System.setProperty("sun.net.client.defaultConnectTimeout", "10000");
        System.setProperty("sun.net.client.defaultReadTimeout", "10000");

        IClientProfile profile = DefaultProfile.getProfile(REGION, smsProperties.getAccessKey(), smsProperties.getSecretKey());
        try
        {
            DefaultProfile.addEndpoint(REGION, REGION, PRODUCT, DOMAIN);
            IAcsClient acsClient = new DefaultAcsClient(profile);
            SendSmsRequest request = new SendSmsRequest();
            request.setPhoneNumbers(String.join(",", smsMessage.getClientList()));
            request.setSignName(resolveSignName(smsMessage));
            request.setTemplateCode(resolveTemplateCode(smsMessage));
            request.setTemplateParam(JSON.toJSONString(smsMessage.getParams()));
            SendSmsResponse response = acsClient.getAcsResponse(request);
            log.info("短信发送完成，code={}, message={}", response.getCode(), response.getMessage());
            return "OK".equalsIgnoreCase(response.getCode());
        }
        catch (ClientException e)
        {
            log.error("调用阿里云短信发送失败", e);
            return false;
        }
    }

    private String resolveSignName(SmsMessage smsMessage)
    {
        if (StringUtils.isNotEmpty(smsMessage.getSignName()))
        {
            return smsMessage.getSignName();
        }
        return smsProperties.getSigns().get(smsMessage.getTemplateName());
    }

    private String resolveTemplateCode(SmsMessage smsMessage)
    {
        if (StringUtils.isNotEmpty(smsMessage.getTemplateCode()))
        {
            return smsMessage.getTemplateCode();
        }
        return smsProperties.getChannels().get(smsMessage.getTemplateName());
    }

    @Override
    public void fail(SmsMessage smsMessage)
    {
        log.error("短信发送失败: {}", smsMessage);
    }
}
