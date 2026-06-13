package com.lion.messagecenter.handler.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gexin.rp.sdk.base.IPushResult;
import com.gexin.rp.sdk.base.impl.AppMessage;
import com.gexin.rp.sdk.base.impl.ListMessage;
import com.gexin.rp.sdk.base.impl.SingleMessage;
import com.gexin.rp.sdk.base.impl.Target;
import com.gexin.rp.sdk.base.payload.APNPayload;
import com.gexin.rp.sdk.exceptions.RequestException;
import com.gexin.rp.sdk.http.IGtPush;
import com.gexin.rp.sdk.template.TransmissionTemplate;
import com.lion.messagecenter.config.GetuiProperties;
import com.lion.messagecenter.model.AppPushMessage;

/**
 * 个推消息处理器
 *
 * <p>接入个推 SDK：
 * 单推、批量推、群推都在同一个 handler 内完成，由消息模型里的 `clientList / groupPush`
 * 决定具体走哪条分发路径。</p>
 *
 * @author ruoyi
 */
@Component
@ConditionalOnProperty(prefix = "message-center.getui", name = "enabled", havingValue = "true")
public class GetuiAppPushMessageHandler implements AppPushMessageHandler
{
    private static final Logger log = LoggerFactory.getLogger(GetuiAppPushMessageHandler.class);

    private static final String HOST = "http://sdk.open.api.igexin.com/apiex.htm";

    private final GetuiProperties getuiProperties;

    private final ObjectMapper objectMapper;

    public GetuiAppPushMessageHandler(GetuiProperties getuiProperties, ObjectMapper objectMapper)
    {
        this.getuiProperties = getuiProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean process(AppPushMessage appPushMessage)
    {
        if (appPushMessage == null)
        {
            return false;
        }
        IGtPush push = new IGtPush(HOST, getuiProperties.getAppKey(), getuiProperties.getMasterSecret());
        if (appPushMessage.isGroupPush())
        {
            return pushMessageToApp(push, appPushMessage);
        }
        if (appPushMessage.getClientList() == null || appPushMessage.getClientList().isEmpty())
        {
            return false;
        }
        if (appPushMessage.getClientList().size() == 1)
        {
            return pushToSingle(push, appPushMessage);
        }
        return pushToList(push, appPushMessage);
    }

    @Override
    public void fail(AppPushMessage appPushMessage)
    {
        log.error("个推消息处理失败: {}", appPushMessage);
    }

    private boolean pushToSingle(IGtPush push, AppPushMessage appPushMessage)
    {
        TransmissionTemplate template = getTransmissionTemplate(appPushMessage);
        SingleMessage message = new SingleMessage();
        message.setOffline(true);
        message.setOfflineExpireTime(TimeUnit.HOURS.toMillis(1L));
        message.setData(template);
        message.setPushNetWorkType(0);

        Target target = new Target();
        target.setAppId(getuiProperties.getAppId());
        target.setClientId(appPushMessage.getClientList().get(0));

        try
        {
            IPushResult result = push.pushMessageToSingle(message, target);
            log.info("个推单推完成，title={}, response={}", appPushMessage.getTitle(), result == null ? null : result.getResponse());
            return result != null;
        }
        catch (RequestException e)
        {
            log.error("个推单推异常: {}", e.getMessage(), e);
            try
            {
                IPushResult retryResult = push.pushMessageToSingle(message, target, e.getRequestId());
                return retryResult != null;
            }
            catch (Exception ex)
            {
                log.error("个推单推重试失败", ex);
                return false;
            }
        }
    }

    private boolean pushToList(IGtPush push, AppPushMessage appPushMessage)
    {
        TransmissionTemplate template = getTransmissionTemplate(appPushMessage);
        ListMessage message = new ListMessage();
        message.setOffline(true);
        message.setOfflineExpireTime(TimeUnit.HOURS.toMillis(1L));
        message.setData(template);
        message.setPushNetWorkType(0);

        String taskId = push.getContentId(message);
        List<Target> targetList = new ArrayList<>();
        boolean success = true;
        for (String clientId : appPushMessage.getClientList())
        {
            Target target = new Target();
            target.setAppId(getuiProperties.getAppId());
            target.setClientId(clientId);
            targetList.add(target);

            if (targetList.size() % 500 == 0 || appPushMessage.getClientList().lastIndexOf(clientId) + 1 == appPushMessage.getClientList().size())
            {
                try
                {
                    IPushResult result = push.pushMessageToList(taskId, targetList);
                    log.info("个推批量推完成，title={}, batchSize={}, response={}",
                        appPushMessage.getTitle(), targetList.size(), result == null ? null : result.getResponse());
                    success = success && result != null;
                }
                catch (RequestException e)
                {
                    log.error("个推批量推异常: {}", e.getMessage(), e);
                    success = false;
                }
                targetList.clear();
            }
        }
        return success;
    }

    private boolean pushMessageToApp(IGtPush push, AppPushMessage appPushMessage)
    {
        TransmissionTemplate template = getTransmissionTemplate(appPushMessage);
        AppMessage message = new AppMessage();
        message.setData(template);
        message.setOffline(true);
        message.setOfflineExpireTime(TimeUnit.HOURS.toMillis(1L));
        List<String> appIdList = new ArrayList<>();
        appIdList.add(getuiProperties.getAppId());
        message.setAppIdList(appIdList);
        try
        {
            IPushResult result = push.pushMessageToApp(message);
            log.info("个推群推完成，title={}, response={}", appPushMessage.getTitle(), result == null ? null : result.getResponse());
            return result != null;
        }
        catch (RequestException e)
        {
            log.error("个推群推异常: {}", e.getMessage(), e);
            return false;
        }
    }

    private TransmissionTemplate getTransmissionTemplate(AppPushMessage appPushMessage)
    {
        TransmissionTemplate template = new TransmissionTemplate();
        template.setAppId(getuiProperties.getAppId());
        template.setAppkey(getuiProperties.getAppKey());
        String json = "";
        try
        {
            json = objectMapper.writeValueAsString(appPushMessage);
        }
        catch (JsonProcessingException e)
        {
            log.error("个推消息序列化失败", e);
        }
        template.setTransmissionContent(json);
        template.setTransmissionType(2);

        APNPayload payload = new APNPayload();
        APNPayload.DictionaryAlertMsg alertMsg = new APNPayload.DictionaryAlertMsg();
        alertMsg.setLocKey(appPushMessage.getTitle());
        alertMsg.setTitle(Optional.ofNullable(appPushMessage.getTitle()).orElse("您有一条新的消息"));
        alertMsg.setBody(appPushMessage.getContent());
        payload.setAlertMsg(alertMsg);
        payload.addCustomMsg("payload", json);
        template.setAPNInfo(payload);
        return template;
    }
}
