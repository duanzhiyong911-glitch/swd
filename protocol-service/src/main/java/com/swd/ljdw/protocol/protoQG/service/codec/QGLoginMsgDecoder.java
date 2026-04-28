package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.pojo.LoginMsg;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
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
 * @since 2021/12/7
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGLoginMsgDecoder extends ByteToMessageDecoder {
    private static final int IMEI_START_INDEX = PackageConstant.BODY_START_INDEX;
    private static final int IMEI_LENGTH = 8;

    private static final int IMEI_SUBSTRING_INDEX = 1;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[终端登录],orgin={}", HexStringUtils.splitHexString(in));
        byte[] imeiArr = ByteBufUtil.getBytes(in, IMEI_START_INDEX, IMEI_LENGTH);
        out.add(new LoginMsg(HexStringUtils.toHexString(imeiArr).substring(IMEI_SUBSTRING_INDEX)));

        /*
         *  fix exception
         *  [
         *    io.netty.handler.codec.DecoderException: QGLoginMsgDecoder.decode() did not read anything but decoded a message.
         *      at io.netty.handler.codec.ByteToMessageDecoder.callDecode(ByteToMessageDecoder.java:448)
         *  ]
         *  ByteToMessageDecoder为防止无限循环解析，要求解析的消息每次decode后消息长度有变化
         * 此处登录消息已处理完成，抛弃整条消息
         */
        in.skipBytes(in.readableBytes());
    }
}
