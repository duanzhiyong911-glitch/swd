package com.swd.ljdw.protocol.common.channelHandler.command;

import io.netty.channel.*;
import io.netty.util.AttributeKey;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * 抽象命令选择器
 *
 * @author LSY
 * @since 2021/11/1
 */
public abstract class AbstractCommSelectHandler extends ChannelInboundHandlerAdapter implements ApplicationContextAware {

    public static final String DEFAULT_COMM_SELECT_HANDLER_KEY= "commSelectHandler";
    public static final String DEFAULT_COMM_HANDLER_KEY = "commHandler";
    public static final PassThroughHandler<Object> PASS_THROUGH_HANDLER = new PassThroughHandler<>();

    protected ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        @SuppressWarnings("unchecked")
        List<ChannelHandler> commHandlerList = selectHandler(ctx, msg);
        ChannelPipeline pipeline = ctx.pipeline();
        List<String> disposableHandlerList = new ArrayList<>(commHandlerList.size());
        try {
            for (ChannelHandler commHandler : commHandlerList) {
                String commSelectHandlerName = getHandlerName(ctx, DEFAULT_COMM_SELECT_HANDLER_KEY);
                String commHandlerName = getHandlerName(ctx, DEFAULT_COMM_HANDLER_KEY) + commHandler.getClass().getSimpleName();
                disposableHandlerList.add(commHandlerName);
                pipeline.addAfter(commSelectHandlerName, commHandlerName, commHandler);
            }
            ctx.fireChannelRead(msg);
        } finally {
            for (String disposable : disposableHandlerList) {
                pipeline.remove(disposable);
            }
        }
    }

    /**
     * 获取处理器名称
     * @param ctx 处理器上下文
     * @param key 处理器名称属性键
     * @return 处理器名称
     */
    private String getHandlerName(ChannelHandlerContext ctx, String key) {
        Channel channel = ctx.channel();
        AttributeKey<String> attributeKey = AttributeKey.valueOf(key);
        if (channel.hasAttr(attributeKey)) {
            return channel.attr(attributeKey).get();
        } else {
            throw new NoSuchElementException("can not found attributeKey of " + key);
        }
    }

    /**
     * 查找处理器
     *
     * @param ctx 上下文
     * @param msg 消息
     * @return 对应处理器
     */
    protected abstract List<ChannelHandler> selectHandler(ChannelHandlerContext ctx, Object msg);
}
