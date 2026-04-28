package com.swd.ljdw.protocol.protoHC11.server.codec.decoder;

import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11HeartbeatLK2Msg;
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
public class Hc11HeartbeatLK2Decoder extends MessageToMessageDecoder<PackageData> {
    @Override
    protected void decode(ChannelHandlerContext ctx, PackageData msg, List<Object> out) throws Exception {
        String imei = PacketUtil.deviceIdToImei(msg.getMsgHeader().getDeviceId());
        log.info(">>>>>>>[缓存心跳包],imei={},originalBytes={}", imei, HexStringUtils.splitHexString(msg.getOriginalBytes()));
        String[] msgBodyArr = PacketUtil.getStrMsgBodyArr(msg.getMsgBodyBytes());
        Hc11HeartbeatLK2Msg heartbeatLK2Msg = Hc11HeartbeatLK2Msg.builder()
                .deviceId(msg.getMsgHeader().getDeviceId())
                .stepNumber(msgBodyArr[1])
                .rollCount(msgBodyArr[2])
                .power(msgBodyArr[3])
                .accState(msgBodyArr[4])
                .oilCircuitState(msgBodyArr[5])
                .chargedState(msgBodyArr[6]).build();
        out.add(heartbeatLK2Msg);
    }

}
