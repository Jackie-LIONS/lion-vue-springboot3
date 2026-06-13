package com.lion.framework.websocket.core;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.lion.common.utils.StringUtils;

/**
 * STOMP 用户专属队列地址工具。
 *
 * <p>统一约定用户专属队列命名为 `/queue/{module}.{userId}`，这样可以同时满足：</p>
 * <p>1. 地址上能直接看出消息属于哪个业务模块；</p>
 * <p>2. 地址上能直接看出消息属于哪个用户；</p>
 * <p>3. SUBSCRIBE 拦截器可以按统一规则校验“只能订阅自己”。</p>
 */
public final class StompQueueDestinationUtils
{
    private static final Pattern USER_QUEUE_PATTERN = Pattern.compile("^/queue/([a-zA-Z0-9_-]+)\\.(\\d+)$");

    private StompQueueDestinationUtils()
    {
    }

    /**
     * 构造用户专属队列地址。
     *
     * @param module 模块名，如 message-center、audit、workflow
     * @param userId 用户 ID
     * @return 形如 /queue/{module}.{userId} 的地址
     */
    public static String buildUserQueue(String module, Object userId)
    {
        if (StringUtils.isEmpty(module) || userId == null)
        {
            throw new IllegalArgumentException("模块名和用户ID不能为空");
        }
        return "/queue/" + module + "." + userId;
    }

    /**
     * 判断是否命中统一的“用户专属队列”命名规则。
     */
    public static boolean isUserQueueDestination(String destination)
    {
        return USER_QUEUE_PATTERN.matcher(StringUtils.defaultString(destination)).matches();
    }

    /**
     * 从队列地址中解析出订阅的用户 ID。
     *
     * @param destination 队列地址
     * @return 地址中声明的用户 ID；未命中统一格式时返回 null
     */
    public static String extractUserId(String destination)
    {
        Matcher matcher = USER_QUEUE_PATTERN.matcher(StringUtils.defaultString(destination));
        if (matcher.matches())
        {
            return matcher.group(2);
        }
        return null;
    }
}
