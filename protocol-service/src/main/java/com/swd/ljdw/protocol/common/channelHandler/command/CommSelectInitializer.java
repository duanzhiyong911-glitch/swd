package com.swd.ljdw.protocol.common.channelHandler.command;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.util.AttributeKey;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/**
 * 命令选择器初始化<p>
 *
 * @author LSY
 * @since 2021/11/1
 */
public class CommSelectInitializer<T extends AbstractCommSelectHandler> extends ChannelInitializer<Channel> implements ApplicationContextAware {

    public static final String DEFAULT_COMM_SELECT_HANDLER_NAME = "commSelectHandler";
    public static final String DEFAULT_COMM_HANDLER_NAME = "commHandler";

    protected final String commSelectHandlerName;
    protected final String commHandlerName;
    protected final Class<T> commSelectHandlerClass;

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    public CommSelectInitializer(Class<T> commSelectHandlerClass) {
        this(DEFAULT_COMM_SELECT_HANDLER_NAME, DEFAULT_COMM_HANDLER_NAME, commSelectHandlerClass);
    }

    public CommSelectInitializer(String commSelectHandlerName, String commHandlerName, Class<T> commSelectHandlerClass) {
        this.commSelectHandlerName = commSelectHandlerName;
        this.commHandlerName = commHandlerName;
        this.commSelectHandlerClass = commSelectHandlerClass;
    }

    @Override
    protected void initChannel(Channel channel) throws Exception {
        T commSelectHandler = getCommSelectHandler();
        setAttributeKey(channel, AbstractCommSelectHandler.DEFAULT_COMM_SELECT_HANDLER_KEY, commSelectHandlerName);
        setAttributeKey(channel, AbstractCommSelectHandler.DEFAULT_COMM_HANDLER_KEY, commHandlerName);
        channel.pipeline().addLast(commSelectHandlerName,commSelectHandler);
    }

    /**
     * 设置属性
     * @param channel channel
     * @param key 属性键
     * @param value 属性值
     */
    private void setAttributeKey(Channel channel, String key, String value) {
        channel.attr(AttributeKey.valueOf(key)).set(value);
    }

    /**
     * 创建命令选择器
     *
     * @return 命令选择器
     */
    protected T getCommSelectHandler() {
        return applicationContext.getBean(commSelectHandlerClass);
    }
}
