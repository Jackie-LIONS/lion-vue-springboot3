package com.lion.common.core.domain.model;

/**
 * 微信小程序登录态中的用户标识信息
 *
 * <p>这个对象承载的是“微信身份”而不是系统登录用户，后续会交给认证 Provider
 * 去查找/注册本地用户，再转换成若依已有的 LoginUser。</p>
 *
 * @author ruoyi
 */
public class WxMiniappLoginUser
{
    /**
     * 当前小程序 appId
     */
    private String appId;

    /**
     * 微信小程序 openId
     */
    private String openId;

    /**
     * 微信开放平台 unionId，某些场景下可能为空
     */
    private String unionId;

    /**
     * 小程序端提交的昵称
     */
    private String nickName;

    /**
     * 小程序端提交的头像
     */
    private String avatar;

    public String getAppId()
    {
        return appId;
    }

    public void setAppId(String appId)
    {
        this.appId = appId;
    }

    public String getOpenId()
    {
        return openId;
    }

    public void setOpenId(String openId)
    {
        this.openId = openId;
    }

    public String getUnionId()
    {
        return unionId;
    }

    public void setUnionId(String unionId)
    {
        this.unionId = unionId;
    }

    public String getNickName()
    {
        return nickName;
    }

    public void setNickName(String nickName)
    {
        this.nickName = nickName;
    }

    public String getAvatar()
    {
        return avatar;
    }

    public void setAvatar(String avatar)
    {
        this.avatar = avatar;
    }
}
