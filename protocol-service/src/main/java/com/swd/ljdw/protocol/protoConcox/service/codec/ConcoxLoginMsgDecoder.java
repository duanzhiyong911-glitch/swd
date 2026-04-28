package com.swd.ljdw.protocol.protoConcox.service.codec;

import com.swd.ljdw.protocol.pojo.LoginMsg;
import com.swd.ljdw.protocol.protoConcox.common.PackageConstant;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2022/1/10
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class ConcoxLoginMsgDecoder extends ByteToMessageDecoder {

    private static final int IMEI_LENGTH = 8;
    private static final int IMEI_IGNORE_INDEX = 1;

    private static final int TYPE_CODE_LENGTH = 2;
    private static final int ZONE_ID_LANG_LENGTH = 2;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[登录信息],orgin={}", HexStringUtils.splitHexString(in));
        int bodyStartIndex = ctx.channel().attr(PackageConstant.BODY_START_INDEX_ATTR_KEY).get();
        String imei = parseImei(in, bodyStartIndex);
        out.add(new LoginMsg(imei));
        in.skipBytes(in.readableBytes());
    }

    private String parseImei(ByteBuf in, int bodyStartIndex) {
        byte[] imeiByteArr = ByteBufUtil.getBytes(in, bodyStartIndex, IMEI_LENGTH);
        return BCD8421Operater.bcdString(imeiByteArr).substring(IMEI_IGNORE_INDEX);
    }
}
