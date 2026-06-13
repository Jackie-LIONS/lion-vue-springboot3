package com.lion.messagecenter.handler.email;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import com.lion.common.utils.StringUtils;
import com.lion.messagecenter.config.MessageCenterEmailProperties;
import com.lion.messagecenter.model.EmailMessage;

/**
 * SMTP 邮件处理器
 *
 * <p>这里采用最稳妥的实现方式：直接使用 Spring Mail 发送文本邮件。
 * 后续如果你要接模板引擎，也只需要在这里扩展模板渲染，不影响 MQ、监听器和业务调用。</p>
 *
 * @author ruoyi
 */
@Component
@ConditionalOnBean(JavaMailSender.class)
public class SmtpEmailMessageHandler implements EmailMessageHandler
{
    private static final Logger log = LoggerFactory.getLogger(SmtpEmailMessageHandler.class);

    private final JavaMailSender mailSender;

    private final MessageCenterEmailProperties emailProperties;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public SmtpEmailMessageHandler(JavaMailSender mailSender, MessageCenterEmailProperties emailProperties)
    {
        this.mailSender = mailSender;
        this.emailProperties = emailProperties;
    }

    @Override
    public boolean process(EmailMessage emailMessage)
    {
        List<String> clientList = emailMessage == null ? null : emailMessage.getClientList();
        if (clientList == null || clientList.isEmpty())
        {
            return false;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailUsername);
        message.setTo(clientList.toArray(new String[0]));
        message.setSubject(emailProperties.getSubject());
        message.setText(renderContent(emailMessage));
        mailSender.send(message);
        return true;
    }

    private String renderContent(EmailMessage emailMessage)
    {
        String template = emailProperties.getTemplates().get(emailMessage.getTemplateCode());
        if (StringUtils.isEmpty(template))
        {
            return emailMessage.getParams() == null ? "" : emailMessage.getParams().toString();
        }
        String content = template;
        Map<String, String> params = emailMessage.getParams();
        if (params != null)
        {
            for (Map.Entry<String, String> entry : params.entrySet())
            {
                content = content.replace("{" + entry.getKey() + "}", StringUtils.nvl(entry.getValue(), ""));
            }
        }
        return content;
    }

    @Override
    public void fail(EmailMessage emailMessage)
    {
        log.error("邮件发送失败: {}", emailMessage);
    }
}
