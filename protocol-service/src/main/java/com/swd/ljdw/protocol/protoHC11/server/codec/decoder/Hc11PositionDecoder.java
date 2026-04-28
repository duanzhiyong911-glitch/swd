package com.swd.ljdw.protocol.protoHC11.server.codec.decoder;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11PositionMsg;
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
public class Hc11PositionDecoder extends MessageToMessageDecoder<PackageData> {
    @Override
    protected void decode(ChannelHandlerContext ctx, PackageData msg, List<Object> out) throws Exception {
        String imei = PacketUtil.deviceIdToImei(msg.getMsgHeader().getDeviceId());
        log.info(">>>>>>>[设备上传定位包],imei={},originalBytes={}", imei, HexStringUtils.splitHexString(msg.getOriginalBytes()));
        String[] msgBodyArr = PacketUtil.getStrMsgBodyArr(msg.getMsgBodyBytes());
        log.info(">>>>>>>[设备上传定位包],imei={},msgBodyArr={}", imei, JSON.toJSONString(msgBodyArr));
        Hc11PositionMsg positionMsg = PacketUtil.positionMsgDecode(imei, msgBodyArr);
        out.add(positionMsg);
    }

}
