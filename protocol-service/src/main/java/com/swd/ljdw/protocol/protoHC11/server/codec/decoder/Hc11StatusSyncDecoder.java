package com.swd.ljdw.protocol.protoHC11.server.codec.decoder;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11StatusSyncMsg;
import com.swd.ljdw.protocol.protoHC11.entity.PackageData;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import io.netty.util.CharsetUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Hc11StatusSyncDecoder extends MessageToMessageDecoder<PackageData> {
    @Override
    protected void decode(ChannelHandlerContext ctx, PackageData msg, List<Object> out) throws Exception {
        String imei = PacketUtil.deviceIdToImei(msg.getMsgHeader().getDeviceId());
        log.info(">>>>>>>[状态同步],imei={},originalBytes={}", imei, HexStringUtils.splitHexString(msg.getOriginalBytes()));
        String msgBody = new String(msg.getMsgBodyBytes(), CharsetUtil.US_ASCII);
        log.info(">>>>>>>[状态同步],msgBody={}", JSON.toJSONString(msgBody));
        String result = msgBody.replace("STU,", "");
        Hc11StatusSyncMsg status = Hc11StatusSyncMsg.parseSyncMsg(result);
        status.setImei(imei);

        out.add(status);
    }
}
