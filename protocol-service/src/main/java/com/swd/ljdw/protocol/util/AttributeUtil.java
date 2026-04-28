package com.swd.ljdw.protocol.util;

import com.swd.ljdw.protocol.constant.BaseProtocolType;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelId;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;

import java.net.InetSocketAddress;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * @author LSY
 * @since 2022/2/18
 */
public class AttributeUtil {
    /** 协议名称 */
    public static final AttributeKey<String> PROTOCOL_NAME_ATTR_KEY = AttributeKey.valueOf("protocolName");
    /** 协议类型 */
    public static final AttributeKey<BaseProtocolType> PROTOCOL_TYPE_ATTRIBUTE_KEY = AttributeKey.valueOf("protocolType");
    /** imei */
    public static final AttributeKey<String> IMEI_ATTR_KEY = AttributeKey.valueOf("imei");
    /** client */
    public static final AttributeKey<InetSocketAddress> CLIENT_ATTR_KEY = AttributeKey.valueOf("client");

    /**
     * 获取协议名称属性
     * @param ctx 上下文
     * @return 协议名称
     */
    public static String getProtocolName(ChannelHandlerContext ctx) {
        return getAttribute(ctx, PROTOCOL_NAME_ATTR_KEY);
    }

    /**
     * 获取协议类型
     * @param channel 通道
     * @return 协议类型
     */
    public static BaseProtocolType getProtocolType(Channel channel) {
        return getAttribute(channel, PROTOCOL_TYPE_ATTRIBUTE_KEY);
    }

    /**
     * 获取指定属性值
     * @param ctx 上下文
     * @param attributeKey 指定属性
     * @param <T> 指定属性类型
     * @return 指定属性值，不存在时返回null
     */
    public static <T> T getAttribute(ChannelHandlerContext ctx, AttributeKey<T> attributeKey) {
        return getAttribute(ctx, attributeKey, (T) null);
    }

    /**
     * 获取指定属性值
     * @param ctx 上下文
     * @param attributeKey 指定属性
     * @param defaultValue 默认值
     * @param <T> 指定属性类型
     * @return 指定属性值，不存在时返回默认值
     */
    public static <T> T getAttribute(ChannelHandlerContext ctx, AttributeKey<T> attributeKey, T defaultValue) {
        return getAttribute(ctx,attributeKey, (Supplier<T>) ()-> defaultValue);
    }

    /**
     * 获取指定属性值
     * @param ctx 上下文
     * @param attributeKey 指定属性
     * @param defaultValueSupplier 默认值Supplier
     * @param <T> 指定属性类型
     * @return 指定属性值，不存在时返回Supplier生成的默认值
     */
    public static <T> T getAttribute(ChannelHandlerContext ctx, AttributeKey<T> attributeKey, Supplier<T> defaultValueSupplier) {
        Channel channel = Optional.ofNullable(ctx)
                .map(ChannelHandlerContext::channel)
                .orElse(null);

        return getAttribute(channel, attributeKey, defaultValueSupplier);
    }

    /**
     * 获取指定属性值
     * @param channelId 通道id
     * @param attributeKey 指定属性
     * @param <T> 指定属性类型
     * @return 指定属性值，不存在时返回null
     */
    public static <T> T getAttribute(ChannelId channelId, AttributeKey<T> attributeKey) {
        return getAttribute(channelId, attributeKey, (T) null);
    }

    /**
     * 获取指定属性值
     * @param channelId 通道id
     * @param attributeKey 指定属性
     * @param defaultValue 默认值
     * @param <T> 指定属性类型
     * @return 指定属性值，不存在时返回默认值
     */
    public static <T> T getAttribute(ChannelId channelId, AttributeKey<T> attributeKey, T defaultValue) {
        return getAttribute(channelId, attributeKey, (Supplier<T>) ()-> defaultValue);
    }

    /**
     * 获取指定属性值
     * @param channelId 通道id
     * @param attributeKey 指定属性
     * @param defaultValueSupplier 默认值Supplier
     * @param <T> 指定属性类型
     * @return 指定属性值，不存在时返回Supplier生成的默认值
     */
    public static <T> T getAttribute(ChannelId channelId, AttributeKey<T> attributeKey, Supplier<T> defaultValueSupplier) {
        Channel channel = ChannelUtil.getChannelByChannelId(channelId);
        return getAttribute(channel, attributeKey, defaultValueSupplier);
    }

    /**
     * 获取指定属性值
     * @param channel 通道
     * @param attributeKey 指定属性
     * @param <T> 指定属性类型
     * @return 指定属性值，不存在时返回null
     */
    public static <T> T getAttribute(Channel channel, AttributeKey<T> attributeKey) {
        return getAttribute(channel, attributeKey, (T) null);
    }

    /**
     * 获取指定属性值
     * @param channel 通道
     * @param attributeKey 指定属性
     * @param defaultValue 默认值
     * @param <T> 指定属性类型
     * @return 指定属性值，不存在时返回默认值
     */
    public static <T> T getAttribute(Channel channel, AttributeKey<T> attributeKey, T defaultValue) {
        return getAttribute(channel, attributeKey, (Supplier<T>) ()-> defaultValue);
    }

    /**
     * 获取指定属性值
     * @param channel 通道
     * @param attributeKey 指定属性
     * @param defaultValueSupplier 默认值Supplier
     * @param <T> 指定属性类型
     * @return 指定属性值，不存在时返回Supplier生成的默认值
     */
    public static <T> T getAttribute(Channel channel, AttributeKey<T> attributeKey, Supplier<T> defaultValueSupplier) {
        return Optional.ofNullable(channel)
                .map(arg -> arg.attr(attributeKey))
                .map(Attribute::get)
                .orElseGet(defaultValueSupplier);
    }
}
