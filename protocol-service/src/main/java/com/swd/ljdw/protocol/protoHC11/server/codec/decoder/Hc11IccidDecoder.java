package com.swd.ljdw.protocol.protoHC11.server.codec.decoder;

import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11IccIdMsg;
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
public class Hc11IccidDecoder extends MessageToMessageDecoder<PackageData> {
    @Override
    protected void decode(ChannelHandlerContext ctx, PackageData msg, List<Object> out) throws Exception {
        String imei = PacketUtil.deviceIdToImei(msg.getMsgHeader().getDeviceId());
        log.info(">>>>>>>[设备上传ICCID],imei={},originalBytes={}", imei, HexStringUtils.splitHexString(msg.getOriginalBytes()));
        String[] msgBodyArr = PacketUtil.getStrMsgBodyArr(msg.getMsgBodyBytes());
        String iccId = msgBodyArr[1];
        Hc11IccIdMsg iccidMsg = Hc11IccIdMsg.builder()
                .imei(imei)
                .iccId(iccId).build();
        out.add(iccidMsg);
    }


}
