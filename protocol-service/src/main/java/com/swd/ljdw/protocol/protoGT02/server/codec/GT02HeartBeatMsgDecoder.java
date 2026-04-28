package com.swd.ljdw.protocol.protoGT02.server.codec;

import com.swd.ljdw.protocol.pojo.LoginMsg;
import com.swd.ljdw.protocol.protoGT02.common.PackageConstant;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2021/12/16
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GT02HeartBeatMsgDecoder extends MessageToMessageDecoder<String> {
    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(PackageConstant.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>[心跳信息],imei={},orgin={}",imei, msg);
        out.add(new LoginMsg(imei));
    }
}
