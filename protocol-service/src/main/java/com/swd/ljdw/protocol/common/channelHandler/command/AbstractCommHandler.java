package com.swd.ljdw.protocol.common.channelHandler.command;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

import java.util.Objects;

/**
 * 命令处理器
 * @author LSY
 * @since 2021/11/1
 */
public abstract class AbstractCommHandler<T> extends ChannelInboundHandlerAdapter {
    
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        @SuppressWarnings("unchecked")
        T comm = (T) msg;
        Object process = process(ctx, comm);
        if (Objects.nonNull(process)) {
            ctx.writeAndFlush(process)
                    .addListener(writeAndFlushListener(ctx, comm, process));
        }
    }

    /**
     * 命令处理
     * @param ctx 处理器上下文
     * @param msg 消息
     * @return 响应
     * @throws Exception 异常
     */
    protected abstract Object process(ChannelHandlerContext ctx, T msg) throws Exception;

    /**
     * 响应后的监听器
     * @param ctx 上下文
     * @param msg 消息
     * @param process 响应
     * @return 监听器
     */
    protected ChannelFutureListener writeAndFlushListener(ChannelHandlerContext ctx, T msg, Object process) {
            return ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE;
    }
}