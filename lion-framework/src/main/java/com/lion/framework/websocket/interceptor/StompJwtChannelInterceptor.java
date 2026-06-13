package com.lion.framework.websocket.interceptor;

import java.security.Principal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import com.lion.common.core.domain.model.LoginUser;
import com.lion.common.utils.StringUtils;
import com.lion.framework.web.service.TokenService;
import com.lion.framework.websocket.core.StompLoginUserPrincipal;
import com.lion.framework.websocket.core.StompQueueDestinationUtils;

/**
 * STOMP 入站鉴权拦截器。
 *
 * <p>浏览器升级 WebSocket 握手时通常不会携带若依 JWT，因此这里在 STOMP CONNECT
 * 帧中读取 Authorization 头并复用若依现有 TokenService 做身份解析。</p>
 */
@Component
public class StompJwtChannelInterceptor implements ChannelInterceptor
{
    private static final String AUTHORIZATION = "Authorization";

    @Autowired
    private TokenService tokenService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel)
    {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        if (StompCommand.CONNECT.equals(accessor.getCommand()))
        {
            return authenticate(accessor, message);
        }
        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand()))
        {
            return authorizeSubscribe(accessor, message);
        }
        return message;
    }

    private Message<?> authenticate(StompHeaderAccessor accessor, Message<?> message)
    {
        String token = accessor.getFirstNativeHeader(AUTHORIZATION);
        if (StringUtils.isEmpty(token))
        {
            throw new BadCredentialsException("WebSocket 连接缺少 Authorization");
        }

        LoginUser loginUser = tokenService.getLoginUser(token);
        if (loginUser == null || loginUser.getUserId() == null)
        {
            throw new BadCredentialsException("WebSocket 连接令牌无效或已过期");
        }

        // 复用若依 token 自动续期逻辑，避免长时间在线时 Redis 会话过早失效。
        tokenService.verifyToken(loginUser);

        Principal principal = new StompLoginUserPrincipal(loginUser.getUserId(), loginUser.getUsername());
        accessor.setUser(principal);
        return message;
    }

    private Message<?> authorizeSubscribe(StompHeaderAccessor accessor, Message<?> message)
    {
        Principal principal = accessor.getUser();
        String destination = accessor.getDestination();
        if (principal == null || StringUtils.isEmpty(destination))
        {
            return message;
        }

        // 统一约定用户专属队列为 /queue/{module}.{userId}。
        // 这样不管是 message-center、audit 还是 workflow，都可以走同一套订阅鉴权规则。
        if (StompQueueDestinationUtils.isUserQueueDestination(destination))
        {
            // 订阅阶段必须再次校验 userId，避免客户端伪造地址去监听别人的实时消息。
            String subscribedUserId = StompQueueDestinationUtils.extractUserId(destination);
            if (!principal.getName().equals(subscribedUserId))
            {
                throw new AccessDeniedException("禁止订阅其他用户的消息队列");
            }
        }
        return message;
    }
}
