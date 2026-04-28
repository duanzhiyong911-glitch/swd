package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.pojo.LoginMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.HexStringUtils;

import com.swd.ljdw.protocol.util.NumberUtils;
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
 * @since 2022/9/8
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class RegistrationMsgDecoder extends ByteToMessageDecoder {

    private static final int PROVINCE_ID_LENGTH = 2;
    private static final int CITY_ID_LENGTH = 2;
    private static final int TERMINAL_MANUFACTURER_LENGTH = 5;
    private static final int TERMINAL_MODEL_LENGTH = 20;
    private static final int TERMINAL_ID_LENGTH = 7;
    private static final int LICENSE_PLATE_COLOR_LENGTH = 1;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[终端注册],origin={}", HexStringUtils.splitHexString(in));
        out.add(parse(ctx,in));
        in.skipBytes(in.readableBytes());
    }

    private LoginMsg parse(ChannelHandlerContext ctx, ByteBuf in) {
        byte[] imeiByteArr = ByteBufUtil.getBytes(in, PackageConstant.PHONE_NUM_INDEX, PackageConstant.PHONE_NUM_LENGTH);
        String phoneNum = NumberUtils.addZeroForNum(Long.valueOf(BCD8421Operater.bcdString(imeiByteArr)),12);
        String imei = PacketUtil.phoneToImei(phoneNum);
        return new LoginMsg(imei);
    }

}
