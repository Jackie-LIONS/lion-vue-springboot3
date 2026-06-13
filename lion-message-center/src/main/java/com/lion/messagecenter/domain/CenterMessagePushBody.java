package com.lion.messagecenter.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import com.lion.common.xss.Xss;

/**
 * 站内消息推送请求体
 *
 * @author ruoyi
 */
public class CenterMessagePushBody
{
    @NotBlank(message = "模块类型不能为空")
    private String moduleType;

    private String subModuleType;

    private String referenceId;

    @Xss(message = "消息标题不能包含脚本字符")
    @NotBlank(message = "消息标题不能为空")
    @Size(max = 100, message = "消息标题长度不能超过100个字符")
    private String title;

    @NotBlank(message = "消息内容不能为空")
    @Size(max = 1000, message = "消息内容长度不能超过1000个字符")
    private String content;

    private String jumpType;

    private String jumpUrl;

    private String jumpParam;

    @NotEmpty(message = "接收人不能为空")
    private Long[] receiverIds;

    public String getModuleType()
    {
        return moduleType;
    }

    public void setModuleType(String moduleType)
    {
        this.moduleType = moduleType;
    }

    public String getSubModuleType()
    {
        return subModuleType;
    }

    public void setSubModuleType(String subModuleType)
    {
        this.subModuleType = subModuleType;
    }

    public String getReferenceId()
    {
        return referenceId;
    }

    public void setReferenceId(String referenceId)
    {
        this.referenceId = referenceId;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    public String getJumpType()
    {
        return jumpType;
    }

    public void setJumpType(String jumpType)
    {
        this.jumpType = jumpType;
    }

    public String getJumpUrl()
    {
        return jumpUrl;
    }

    public void setJumpUrl(String jumpUrl)
    {
        this.jumpUrl = jumpUrl;
    }

    public String getJumpParam()
    {
        return jumpParam;
    }

    public void setJumpParam(String jumpParam)
    {
        this.jumpParam = jumpParam;
    }

    public Long[] getReceiverIds()
    {
        return receiverIds;
    }

    public void setReceiverIds(Long[] receiverIds)
    {
        this.receiverIds = receiverIds;
    }
}
