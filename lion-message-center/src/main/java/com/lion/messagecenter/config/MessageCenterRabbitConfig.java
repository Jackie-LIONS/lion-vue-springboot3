package com.lion.messagecenter.config;

import java.util.List;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.ContentTypeDelegatingMessageConverter;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.lion.messagecenter.constant.MessageQueueConstants;

/**
 * 消息中心 RabbitMQ 队列声明
 *
 * <p>当前采用与 qnyz 类似的“一个通道一个队列”的方式，先用默认交换机直投队列。
 * 这样业务发消息时只需要知道目标队列名，后续如果要升级成自定义 Exchange/RouteKey，
 * 也只需要在这一层调整，不影响业务调用代码。</p>
 *
 * @author ruoyi
 */
@Configuration
public class MessageCenterRabbitConfig
{
    /**
     * 默认使用 JSON 消息体；同时兼容消费历史 JDK 序列化消息，避免重启时因旧消息报错。
     */
    @Bean
    public MessageConverter rabbitMessageConverter()
    {
        Jackson2JsonMessageConverter jsonConverter = new Jackson2JsonMessageConverter();

        // 仅对白名单内的历史消息模型开放反序列化，避免旧队列遗留消息在重启时持续报错。
        SimpleMessageConverter legacyConverter = new SimpleMessageConverter();
        legacyConverter.setAllowedListPatterns(List.of(
            "com.lion.messagecenter.model.*",
            "java.lang.*",
            "java.util.*"));

        ContentTypeDelegatingMessageConverter converter = new ContentTypeDelegatingMessageConverter(jsonConverter);
        converter.addDelegate("application/json", jsonConverter);
        converter.addDelegate("application/x-java-serialized-object", legacyConverter);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter rabbitMessageConverter)
    {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(rabbitMessageConverter);
        return rabbitTemplate;
    }

    @Bean(name = "rabbitListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
        SimpleRabbitListenerContainerFactoryConfigurer configurer,
        ConnectionFactory connectionFactory,
        MessageConverter rabbitMessageConverter)
    {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        factory.setMessageConverter(rabbitMessageConverter);
        return factory;
    }

    @Bean
    public Queue centerMessageQueue()
    {
        return new Queue(MessageQueueConstants.CENTER_QUEUE, true);
    }

    @Bean
    public Queue smsMessageQueue()
    {
        return new Queue(MessageQueueConstants.SMS_QUEUE, true);
    }

    @Bean
    public Queue emailMessageQueue()
    {
        return new Queue(MessageQueueConstants.EMAIL_QUEUE, true);
    }

    @Bean
    public Queue appPushMessageQueue()
    {
        return new Queue(MessageQueueConstants.APP_PUSH_QUEUE, true);
    }

    @Bean
    public Queue wxMessageQueue()
    {
        return new Queue(MessageQueueConstants.WX_QUEUE, true);
    }
}
