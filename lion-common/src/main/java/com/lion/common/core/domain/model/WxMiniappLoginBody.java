package com.lion.common.core.domain.model;

/**
 * 微信小程序登录请求体
 *
 * <p>小程序前端先调用 wx.login 拿到临时 code，再把 code 与用户基础资料传给后端。
 * 后端会用 code 去微信官方接口换取 openId/unionId，然后完成查找用户、自动注册和签发 token。</p>
 *
 * @author ruoyi
 */
public class WxMiniappLoginBody
{
    /**
     * 当前登录对应的小程序 appId，多小程序场景下建议显式传入
     */
    private String appId;

    /**
     * 微信小程序 wx.login 返回的临时 code
     */
    private String code;

    /**
     * 小程序端拿到的昵称，首次自动注册时用于初始化用户昵称
     */
    private String nickName;

    /**
     * 小程序端拿到的头像地址，首次自动注册或后续补全头像时使用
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

    public String getCode()
    {
        return code;
    }

    public void setCode(String code)
    {
        this.code = code;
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
