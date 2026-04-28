package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.ApplicationContextUtils;
import com.swd.ljdw.protocol.util.BitOperator;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Slf4j
public class PositionRemoteControlStatusParser {


    public static Position parseRemoteControlStatus(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        byte[] infoData = attachInfo.getInfoData();
        try {
            if (Objects.nonNull(typeByImei)) {
                Integer machineTypeId = typeByImei.getMachineTypeId();
                if (MachineTypeEnum.G431.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G481X.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G481Z.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G481D.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G432.equalByMachineId(machineTypeId)) {
                    // 0x00 远程开机 、 远程关机 0x01、0x02
                    int zMark = BitOperator.byteToInteger(infoData);

                    String imei = position.getImei();
                    TerminalService terminalService = ApplicationContextUtils.getBean(TerminalService.class);
                    // 缓存上的状态是远程关机，则更新为开机，让设备上线
                    if (zMark == 0) {
                        log.info("设备在线-远程开机-imei={}", imei);
                        terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO);
                        //更新最新通讯时间及首次激活
                        terminalService.updatePacketTimeAndActiveTime(imei);
                        //更新在线状态及统计
                        terminalService.updateOnline(imei);
                    } else {
                        log.info("设备在线-远程关机-imei={}", imei);
                        terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES);
                        //更新为远程关机，让设备离线
                        terminalService.delOnlineCacheByImei(imei);
                    }
                    return position;
                }
            }
        } catch (Exception e) {
            log.error("远程控制状态解析异常", e);
        }
        return position;
    }


    public static Position parseStatus(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        byte[] infoData = attachInfo.getInfoData();
        try {
            if (Objects.nonNull(typeByImei)) {
                Integer machineTypeId = typeByImei.getMachineTypeId();
                if (MachineTypeEnum.G612.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G612A.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.S17L.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.S17LA.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G431.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G481X.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G481Z.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G481D.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G432.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.CD71.equalByMachineId(machineTypeId)) {
                    int positionFirstMode = BitOperator.getBitAt(infoData, 13);
                    int onOff = BitOperator.getBitAt(infoData, 14);
                    position.getExDataMap().put(LocationEumDef.POSITION_FIRST_MODE_KEY, String.valueOf(positionFirstMode));
                    position.getExDataMap().put(LocationEumDef.VOICE_ACTIVATED_RECORDING_SWITCH_KEY, String.valueOf(onOff));
                    return position;
                }
            }
        } catch (Exception e) {
            log.error("状态解析异常", e);
        }
        return position;
    }
}
