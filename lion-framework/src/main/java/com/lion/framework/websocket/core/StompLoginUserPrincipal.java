package com.lion.framework.websocket.core;

import java.io.Serial;
import java.io.Serializable;
import java.security.Principal;

/**
 * WebSocket/STOMP 会话使用的登录主体。
 *
 * <p>这里把 Principal 的名称固定为用户 ID 字符串，便于服务端后续通过
 * convertAndSendToUser(userId, ...) 做定向推送。</p>
 */
public class StompLoginUserPrincipal implements Principal, Serializable
{
    @Serial
    private static final long serialVersionUID = 1L;

    private final Long userId;

    private final String username;

    public StompLoginUserPrincipal(Long userId, String username)
    {
        this.userId = userId;
        this.username = username;
    }

    public Long getUserId()
    {
        return userId;
    }

    public String getUsername()
    {
        return username;
    }

    @Override
    public String getName()
    {
        return String.valueOf(userId);
    }
}
