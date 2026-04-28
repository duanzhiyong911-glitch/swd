package com.swd.ljdw.protocol.util;

import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.config.ProtocolProperty;
import com.swd.ljdw.protocol.constant.BaseProtocolType;
import com.swd.ljdw.protocol.constant.CacheData;
import io.netty.bootstrap.Bootstrap;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioDatagramChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.EventExecutorGroup;
import io.netty.util.concurrent.GlobalEventExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.util.Assert;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * @author LSY
 * @since 2022/2/17
 */
@Slf4j
public class ServerChannelUtil {
    /** 服务器channel组名称 */
    public static final String SERVER_CHANNEL_GROUP_NAME = "serverChannelGroup";

    /** 服务器channel组 */
    public static final ChannelGroup SERVER_CHANNEL_GROUP = new DefaultChannelGroup(SERVER_CHANNEL_GROUP_NAME, GlobalEventExecutor.INSTANCE, true);

    /**
     * 创建ServerChannel
     * @param applicationContext 应用上下文
     * @param protocolProperty 协议配置
     */
    public static void newServerChannel(ApplicationContext applicationContext, ProtocolProperty protocolProperty) {
        checkNotNullProtocolProperty(protocolProperty);

        if (!isProtocolInUse(protocolProperty)) {
            return;
        }

        BaseProtocolType propertyType = protocolProperty.getBaseProtocolType();
        switch (propertyType) {
            case TCP:
                newTCPServerChannel(applicationContext, protocolProperty);
                break;
            case UDP:
                newUDPServerChannel(applicationContext, protocolProperty);
                break;
            default:
                throw new RuntimeException("不支持的协议类型" + propertyType);
        }
    }

    /**
     * 创建基于TCP协议的ServerChannel
     * @param applicationContext 应用上下文
     * @param protocolProperty 协议配置
     */
    @SuppressWarnings("AlibabaLowerCamelCaseVariableNaming")
    private static void newTCPServerChannel(ApplicationContext applicationContext, ProtocolProperty protocolProperty) {
        //配置服务端的NIO线程组
        EventLoopGroup bossGroup = new NioEventLoopGroup(1);
        EventLoopGroup workerGroup = Objects.isNull(protocolProperty.getWorkerSize())
                ? new NioEventLoopGroup()
                : new NioEventLoopGroup(protocolProperty.getWorkerSize());

        String protocolName = protocolProperty.getProtocolName();
        try {
            ServerBootstrap bootstrap = new ServerBootstrap()
                    .group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .localAddress(protocolProperty.getPort())
                    .option(ChannelOption.SO_BACKLOG, 1024)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childHandler(applicationContext.getBean(protocolProperty.getInitClass()))
                    .childAttr(AttributeUtil.PROTOCOL_NAME_ATTR_KEY, protocolName)
                    .childAttr(AttributeUtil.PROTOCOL_TYPE_ATTRIBUTE_KEY, BaseProtocolType.TCP);

            MsgProcessServiceBase msgProcessService = Objects.nonNull(protocolProperty.getMsgProcessServiceClass())
                    ? applicationContext.getBean(protocolProperty.getMsgProcessServiceClass())
                    : null;

            // 绑定端口，开始接收进来的连接
            ChannelFuture bindFuture = bootstrap.bind();
            Channel serverChannel = bindFuture.channel();
            bindFuture.addListener(future -> {
                if (future.isSuccess()) {
                    if (Objects.nonNull(msgProcessService)) {
                        CacheData.PROTOCOL_MAP.put(protocolName, msgProcessService);
                    }
                    SERVER_CHANNEL_GROUP.add(serverChannel);
                    log.info("启动基于TCP协议的 {} 正在监听：{}", protocolName, serverChannel.localAddress());
                    serverChannel.closeFuture()
                            .addListener(closeFuture -> {
                                log.info("{}协议关闭", protocolName);
                                closeEventLoopGroup(bossGroup,workerGroup);
                            });
                } else {
                    log.error("基于TCP协议的 {} 启动异常或被取消", protocolName, future.cause());
                    closeEventLoopGroup(bossGroup,workerGroup);
                }
            });
        } catch (Exception e) {
            log.error("基于TCP协议的 {} 启动异常", protocolName, e);
            closeEventLoopGroup(bossGroup,workerGroup);
        }
    }

    /**
     * 创建基于UDP协议的ServerChannel
     * @param applicationContext 应用上下文
     * @param protocolProperty 协议配置
     */
    @SuppressWarnings("AlibabaLowerCamelCaseVariableNaming")
    private static void newUDPServerChannel(ApplicationContext applicationContext, ProtocolProperty protocolProperty) {
        EventLoopGroup workerGroup = Objects.isNull(protocolProperty.getWorkerSize())
                ? new NioEventLoopGroup()
                : new NioEventLoopGroup(protocolProperty.getWorkerSize());

        String protocolName = protocolProperty.getProtocolName();
        try {
            Bootstrap bootstrap = new Bootstrap()
                    .group(workerGroup)
                    .channel(NioDatagramChannel.class)
                    .localAddress(protocolProperty.getPort())
                    .option(ChannelOption.SO_BROADCAST, true)
                    .handler(applicationContext.getBean(protocolProperty.getInitClass()))
                    .attr(AttributeUtil.PROTOCOL_NAME_ATTR_KEY, protocolName)
                    .attr(AttributeUtil.PROTOCOL_TYPE_ATTRIBUTE_KEY, BaseProtocolType.UDP);

            MsgProcessServiceBase msgProcessService = Objects.nonNull(protocolProperty.getMsgProcessServiceClass())
                    ? applicationContext.getBean(protocolProperty.getMsgProcessServiceClass())
                    : null;

            // 绑定端口，开始接收进来的连接
            ChannelFuture bindFuture = bootstrap.bind();
            Channel serverChannel = bindFuture.channel();
            bindFuture.addListener(future -> {
                if (future.isSuccess()) {
                    if (Objects.nonNull(msgProcessService)) {
                        CacheData.PROTOCOL_MAP.put(protocolName, msgProcessService);
                    }
                    SERVER_CHANNEL_GROUP.add(serverChannel);
                    log.info("启动基于UDP协议的 {} 正在监听：{}", protocolName, serverChannel.localAddress());
                    serverChannel.closeFuture()
                            .addListener(closeFuture -> {
                                log.info("{}协议关闭", protocolName);
                                closeEventLoopGroup(workerGroup);
                            });
                } else {
                    log.error("基于UDP协议的 {} 启动异常或被取消", protocolName, future.cause());
                    closeEventLoopGroup(workerGroup);
                }
            });
        } catch (Exception e) {
            log.error("基于UDP协议的 {} 启动异常", protocolName, e);
            closeEventLoopGroup(workerGroup);
        }
    }

    /** 关闭所有协议 */
    public static void closeAllServerChannel() {
        SERVER_CHANNEL_GROUP.close()
                .addListener((future -> {
                    if (future.isSuccess()) {
                        log.info("所有协议关闭成功");
                    } else {
                        log.error("关闭所有协议时失败", future.cause());
                    }
                }));
    }

    /**
     * 关闭线程组
     * @param eventLoopGroups 线程组列表
     */
    private static void closeEventLoopGroup(EventLoopGroup... eventLoopGroups) {
        if (Objects.isNull(eventLoopGroups)) {
            return;
        }
        Arrays.stream(eventLoopGroups)
                .filter(Objects::nonNull)
                .forEach(EventExecutorGroup::shutdownGracefully);
    }

    /**
     * 校验协议配置
     * @param protocolProperty 协议配置
     */
    private static void checkNotNullProtocolProperty(ProtocolProperty protocolProperty) {
        Assert.notNull(protocolProperty, "协议配置错误，无法创建ServerChannel");
    }

    /**
     * 协议是否启用
     * @param protocolProperty 协议配置
     * @return 协议是否启用
     */
    private static boolean isProtocolInUse(ProtocolProperty protocolProperty) {
        return Optional.ofNullable(protocolProperty)
                .map(ProtocolProperty::getUseFlag)
                .orElse(true);
    }
}
