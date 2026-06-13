package com.lion.framework.security.auth;

import java.util.Collection;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

/**
 * 微信小程序登录专用认证令牌
 *
 * <p>未认证阶段 principal 存的是微信身份信息；
 * 认证成功后 principal 会被替换为若依已有的 LoginUser。</p>
 *
 * @author ruoyi
 */
public class WxMiniappAuthenticationToken extends AbstractAuthenticationToken
{
    private static final long serialVersionUID = 1L;

    private final Object principal;

    /**
     * 创建未认证的微信登录令牌
     */
    public WxMiniappAuthenticationToken(Object principal)
    {
        super(null);
        this.principal = principal;
        setAuthenticated(false);
    }

    /**
     * 创建已认证的微信登录令牌
     */
    public WxMiniappAuthenticationToken(Object principal, Collection<? extends GrantedAuthority> authorities)
    {
        super(authorities);
        this.principal = principal;
        super.setAuthenticated(true);
    }

    @Override
    public Object getCredentials()
    {
        return "";
    }

    @Override
    public Object getPrincipal()
    {
        return principal;
    }
}
