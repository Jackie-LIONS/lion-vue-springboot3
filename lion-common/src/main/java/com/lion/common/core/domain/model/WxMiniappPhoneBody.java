package com.lion.common.core.domain.model;

/**
 * 微信小程序手机号请求体
 *
 * <p>兼容两种微信取手机号的方式：</p>
 * <p>1. 老方式：前端传 encryptedData + iv，后端用 sessionKey 解密；</p>
 * <p>2. 新方式：前端直接传动态 code，后端通过接口换取手机号。</p>
 *
 * @author ruoyi
 */
public class WxMiniappPhoneBody
{
    /**
     * 当前小程序 appId，多小程序时建议传入
     */
    private String appId;

    /**
     * 微信返回的动态 code
     */
    private String code;

    /**
     * 老版手机号解密所需密文
     */
    private String encryptedData;

    /**
     * 老版手机号解密所需 iv
     */
    private String iv;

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

    public String getEncryptedData()
    {
        return encryptedData;
    }

    public void setEncryptedData(String encryptedData)
    {
        this.encryptedData = encryptedData;
    }

    public String getIv()
    {
        return iv;
    }

    public void setIv(String iv)
    {
        this.iv = iv;
    }
}
