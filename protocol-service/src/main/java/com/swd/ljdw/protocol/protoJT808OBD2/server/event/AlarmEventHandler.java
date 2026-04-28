package com.swd.ljdw.protocol.protoJT808OBD2.server.event;

import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.TerminalService;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * @author LSY
 * @since 2022/11/9
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class AlarmEventHandler extends ChannelInboundHandlerAdapter {
    @Autowired
    private TerminalService terminalService;
    @Autowired
    private MQProducer mqProducer;

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof PositionEvent) {
            processAlarm((PositionEvent) evt);
            //处理报警消息
            processSosMessage((PositionEvent) evt);
        }
        super.userEventTriggered(ctx, evt);
    }

    private void processSosMessage(PositionEvent evt) {
        Set<Integer> alarmNum = Optional.ofNullable(evt)
                .map(PositionEvent::getPosition)
                .map(Position::getAlarmSet)
                .orElse(Collections.emptySet());
        String imei = Optional.ofNullable(evt)
                .map(PositionEvent::getPosition)
                .map(Position::getImei)
                .orElseThrow(IllegalArgumentException::new);
        if(alarmNum.contains(AlarmTypeConstant.ALARM_TYPE_SOS)){
            TerControl terControl = new TerControl();
            terControl.setImei(imei);
            terControl.setControlName(PackageConstant.ENSURE_SOS_MESSAGE);
            terControl.setWebCmd(false);
            String queueKey = terminalService.getCmdQueueByImei(imei);
            mqProducer.sendCmdToGatewayProtocol(terControl, queueKey);
        }
    }

    private void processAlarm(PositionEvent evt) {
        String imei = Optional.ofNullable(evt)
                .map(PositionEvent::getPosition)
                .map(Position::getImei)
                .orElseThrow(IllegalArgumentException::new);
        Set<Integer> alarmSet = Optional.ofNullable(evt)
                .map(PositionEvent::getPosition)
                .map(Position::getAlarmSet)
                .orElse(new HashSet<>());
        Map<String, String> exDataMap = Optional.ofNullable(evt)
                .map(PositionEvent::getPosition)
                .map(Position::getExDataMap)
                .orElse(Collections.emptyMap());

        TerControl terControl = processAlarm(imei, exDataMap, alarmSet);
        if (Objects.nonNull(terControl)) {
            try {
                String queueKey = terminalService.getCmdQueueByImei(imei);
                mqProducer.sendCmdToGatewayProtocol(terControl, queueKey);
            } catch (Exception e) {
                log.error("下发附件上传指令失败, terControl={}", terControl, e);
            }
        }
    }

    private TerControl processAlarm(String imei, Map<String, String> exDataMap, Set<Integer> alarmSet) {
        if (CollectionUtils.containsAny(alarmSet, AlarmTypeConstant.ALARM_TYPE_FDA)) {
            log.info("车道偏移报警不下发附件上传指令，imei：[{}]", imei);
            return null;
        }

        String alarmIdentity = null;
        String attachId = null;
        for (Map.Entry<String, String> entry : exDataMap.entrySet()) {
            String key = entry.getKey();
            if (StringUtils.startsWithIgnoreCase(key, LocationEumDef.EXT_ADAS_ALARM_IDENTITY)) {
                alarmIdentity = entry.getValue();
                attachId = exDataMap.get(LocationEumDef.EXT_ADAS_ALARM_ATTACH_ID + alarmIdentity);
                break;
            }
            //加多一个驾驶员状态监测系统报警
            if (StringUtils.startsWithIgnoreCase(key, LocationEumDef.EXT_DSM_ALARM_IDENTITY)) {
                alarmIdentity = entry.getValue();
                attachId = exDataMap.get(LocationEumDef.EXT_DSM_ALARM_ATTACH_ID + alarmIdentity);
                break;
            }
            //加多一个盲区监测系统报警
            if (StringUtils.startsWithIgnoreCase(key, LocationEumDef.EXT_BSD_ALARM_IDENTITY)) {
                alarmIdentity = entry.getValue();
                attachId = exDataMap.get(LocationEumDef.EXT_BSD_ALARM_ATTACH_ID + alarmIdentity);
                break;
            }
        }
        if (StringUtils.isEmpty(alarmIdentity) || StringUtils.isEmpty(attachId) ) {
            return null;
        }
        TerControl terControl = new TerControl();
        terControl.setImei(imei);
        terControl.setControlName(PackageConstant.ATTACH_REQUEST_PREFIX + PackageConstant.ATTACH_REQUEST_DELIMITER + alarmIdentity + PackageConstant.ATTACH_REQUEST_DELIMITER + attachId);
        terControl.setWebCmd(false);
        return terControl;
    }
}
