package com.swd.ljdw.protocol.common.channelHandler.codec;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;
import io.netty.util.ReferenceCountUtil;

import java.util.Objects;
import java.util.function.Function;

/**
 * @author LSY
 * @since 2021/12/10
 */
@ChannelHandler.Sharable
public class AttrFieldAppendEncoder<T> extends FieldAppendEncoder{

    /** 属性键 */
    private AttributeKey<T> attributeKey;
    /**
     * 属性转换ByteBuf方法<p>
     * <i>需要自行处理属性为空的情况</i><p>
     * 无需转换时直接使用{@link ReferenceCountUtil#retain}
     */
    private Function<T,ByteBuf> convertFunction;

    /** 获取后是否移除属性 */
    private boolean removeAfterUsed;

    /** 获取不到时的默认值 */
    private T defaultValue;

    public AttrFieldAppendEncoder(AttributeKey<T> attributeKey, Function<T, ByteBuf> convertFunction) {
        this(true,attributeKey,convertFunction);
    }

    public AttrFieldAppendEncoder(boolean appendBefore, AttributeKey<T> attributeKey, Function<T, ByteBuf> convertFunction) {
        this(appendBefore,attributeKey,convertFunction,false);
    }

    public AttrFieldAppendEncoder(AttributeKey<T> attributeKey, Function<T, ByteBuf> convertFunction, boolean removeAfterUsed) {
        this(true,attributeKey,convertFunction,removeAfterUsed);
    }

    public AttrFieldAppendEncoder(boolean appendBefore, AttributeKey<T> attributeKey, Function<T, ByteBuf> convertFunction, boolean removeAfterUsed) {
        this(appendBefore,attributeKey,convertFunction,removeAfterUsed,null);
    }

    public AttrFieldAppendEncoder(AttributeKey<T> attributeKey, Function<T, ByteBuf> convertFunction, boolean removeAfterUsed, T defaultValue) {
        this(true,attributeKey,convertFunction,removeAfterUsed,defaultValue);
    }

    public AttrFieldAppendEncoder(boolean appendBefore, AttributeKey<T> attributeKey, Function<T, ByteBuf> convertFunction, boolean removeAfterUsed, T defaultValue) {
        super(appendBefore);
        this.attributeKey = attributeKey;
        this.convertFunction = convertFunction;
        this.removeAfterUsed = removeAfterUsed;
        this.defaultValue = defaultValue;
    }

    @Override
    protected ByteBuf getField(ChannelHandlerContext ctx, ByteBuf msg) {
        Attribute<T> attribute = ctx.channel().attr(attributeKey);
        T attr = attribute.get();
        if (Objects.isNull(attr)) {
            attr = defaultValue;
        }
        ByteBuf apply = convertFunction.apply(attr);
        if (removeAfterUsed) {
            attribute.set(null);
            ReferenceCountUtil.release(attr);
        }
        return apply;
    }
}
