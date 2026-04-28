package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class FalseShutdownDataDecoder extends ByteToMessageDecoder {

    @Autowired
    private MQProducer mqProducerService;
    @Autowired
    private TerminalService terminalService;


    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[假关机心跳],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        int msgId = BitOperator.byteToInteger(ByteBufUtil.getBytes(msgBody, 0, 1));
        if (msgId == 1) {
            int dataLength = BitOperator.byteToInteger(ByteBufUtil.getBytes(msgBody, 1, 1));
            int energyPercentage = BitOperator.byteToInteger(ByteBufUtil.getBytes(msgBody, 2, dataLength));

            HashMap<String, String> exDataMap = new HashMap<>();
            // 电量百分比
            exDataMap.put(LocationEumDef.Ext_Power_Percent, Objects.toString(energyPercentage));

            TerminalStatus terStatus = new TerminalStatus();
            terStatus.setImei(imei);
            terStatus.setExDataMap(exDataMap);
            //状态数据发送网关数据解析模块
            mqProducerService.sendStatusMsg(terStatus);

            log.info("设备在线-远程关机-imei={}", imei);
            terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES);
            //更新为远程关机，让设备离线
            terminalService.delOnlineCacheByImei(imei);

        }
    }
}
