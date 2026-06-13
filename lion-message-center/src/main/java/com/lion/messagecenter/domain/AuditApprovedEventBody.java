package com.lion.messagecenter.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 审核通过事件示例请求体
 *
 * <p>这个对象不是消息通道模型，而是一个“业务事件输入”。
 * 业务层只描述事件本身和可用的接收渠道，具体该拆成哪些消息由消息中心示例服务负责。</p>
 *
 * @author ruoyi
 */
public class AuditApprovedEventBody
{
    @NotBlank(message = "业务单号不能为空")
    private String businessId;

    @NotBlank(message = "业务标题不能为空")
    @Size(max = 100, message = "业务标题长度不能超过100个字符")
    private String businessTitle;

    @NotNull(message = "站内消息接收人不能为空")
    private Long receiverUserId;

    private String mobile;

    private String email;

    private String appClientId;

    private String wxOpenId;

    private String wxAppId;

    private String wxTemplateId;

    private String wxPage;

    public String getBusinessId()
    {
        return businessId;
    }

    public void setBusinessId(String businessId)
    {
        this.businessId = businessId;
    }

    public String getBusinessTitle()
    {
        return businessTitle;
    }

    public void setBusinessTitle(String businessTitle)
    {
        this.businessTitle = businessTitle;
    }

    public Long getReceiverUserId()
    {
        return receiverUserId;
    }

    public void setReceiverUserId(Long receiverUserId)
    {
        this.receiverUserId = receiverUserId;
    }

    public String getMobile()
    {
        return mobile;
    }

    public void setMobile(String mobile)
    {
        this.mobile = mobile;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getAppClientId()
    {
        return appClientId;
    }

    public void setAppClientId(String appClientId)
    {
        this.appClientId = appClientId;
    }

    public String getWxOpenId()
    {
        return wxOpenId;
    }

    public void setWxOpenId(String wxOpenId)
    {
        this.wxOpenId = wxOpenId;
    }

    public String getWxAppId()
    {
        return wxAppId;
    }

    public void setWxAppId(String wxAppId)
    {
        this.wxAppId = wxAppId;
    }

    public String getWxTemplateId()
    {
        return wxTemplateId;
    }

    public void setWxTemplateId(String wxTemplateId)
    {
        this.wxTemplateId = wxTemplateId;
    }

    public String getWxPage()
    {
        return wxPage;
    }

    public void setWxPage(String wxPage)
    {
        this.wxPage = wxPage;
    }
}
