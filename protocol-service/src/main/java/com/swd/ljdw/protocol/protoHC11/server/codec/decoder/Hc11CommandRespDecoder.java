package com.swd.ljdw.protocol.protoHC11.server.codec.decoder;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11CommandRespMsg;
import com.swd.ljdw.protocol.protoHC11.entity.PackageData;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Hc11CommandRespDecoder extends MessageToMessageDecoder<PackageData> {
    @Override
    protected void decode(ChannelHandlerContext ctx, PackageData msg, List<Object> out) throws Exception {
        String imei = PacketUtil.deviceIdToImei(msg.getMsgHeader().getDeviceId());
        log.info(">>>>>>>[指令回复],imei={},originalBytes={}", imei, HexStringUtils.splitHexString(msg.getOriginalBytes()));
        String[] msgBodyArr = PacketUtil.getStrMsgBodyArr(msg.getMsgBodyBytes());
        log.info(">>>>>>>[指令回复],imei={},originalBytes={}", imei, JSON.toJSONString(msgBodyArr));
        Hc11CommandRespMsg commandReply = Hc11CommandRespMsg.builder().imei(imei)
                .msg(JSON.toJSONString(msgBodyArr)).build();
        out.add(commandReply);
    }
}
