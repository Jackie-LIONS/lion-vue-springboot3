package com.lion.messagecenter.handler;

/**
 * 通用消息处理器
 *
 * <p>参考 qnyz 的 handler 设计，每个通道只关心自己的消息模型和发送逻辑。
 * `execute` 统一处理成功/失败分支，`process` 专注于实际发送。</p>
 *
 * @param <T> 消息类型
 * @author ruoyi
 */
public interface MessageHandler<T>
{
    /**
     * 执行消息发送
     *
     * @param message 消息
     */
    default void execute(T message)
    {
        if (!process(message))
        {
            fail(message);
        }
    }

    /**
     * 实际发送处理
     *
     * @param message 消息
     * @return 是否成功
     */
    boolean process(T message);

    /**
     * 失败回调
     *
     * @param message 消息
     */
    void fail(T message);
}
