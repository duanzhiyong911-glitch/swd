package com.swd.ljdw.protocol.protoHC11.server.handler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.StatusEvent;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoHC11.common.PackageConstant;
import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11CommonRespMsg;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11HeartbeatLK2Msg;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Hc11HeartBeatLK2Handler extends AbstractCommHandler<Hc11HeartbeatLK2Msg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, Hc11HeartbeatLK2Msg msg) throws Exception {
        log.info(">>>>>>>[缓存心跳包],imei={},msg={}", PacketUtil.deviceIdToImei(msg.getDeviceId()), JSON.toJSONString(msg));

        TerminalStatus terStatus = new TerminalStatus();
        String imei = PacketUtil.deviceIdToImei(msg.getDeviceId());
        terStatus.setImei(imei);
        HashMap<String, String> exDataMap = new HashMap<>();
        exDataMap.put(LocationEumDef.Ext_Power_Percent, msg.getPower() + "");
        terStatus.setExDataMap(exDataMap);

        ctx.fireUserEventTriggered(new StatusEvent(terStatus));
        return Hc11CommonRespMsg.builder().msg(PackageConstant.HC11_HEART_BEAT_MSG_ID_EXT).build();
    }
}
