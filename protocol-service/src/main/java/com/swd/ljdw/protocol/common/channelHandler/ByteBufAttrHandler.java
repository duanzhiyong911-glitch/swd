package com.swd.ljdw.protocol.common.channelHandler;

import io.netty.buffer.ByteBuf;
import io.netty.util.AttributeKey;

/**
 * @author LSY
 * @since 2021/12/9
 */
public class ByteBufAttrHandler extends AttrHandler<ByteBuf> {

    public ByteBufAttrHandler(Integer startIndex, AttributeKey<ByteBuf> attributeKey) {
        super(startIndex, attributeKey, ByteBuf::retain);
    }

    public ByteBufAttrHandler(Integer startIndex, Integer endIndex, AttributeKey<ByteBuf> attributeKey) {
        super(startIndex, endIndex, attributeKey, ByteBuf::retain);
    }
}
