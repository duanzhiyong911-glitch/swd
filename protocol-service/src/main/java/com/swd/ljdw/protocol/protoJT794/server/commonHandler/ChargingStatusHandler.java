package com.swd.ljdw.protocol.protoJT794.server.commonHandler;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.protoJT794.common.PacketConstant;
import com.swd.ljdw.protocol.protoJT794.entity.AttachInfo;
import com.swd.ljdw.protocol.protoJT794.entity.request.LocationMsg;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author xJh
 * @since  2026/1/14
 * 0XF6 充电状态解析
 **/
@Component
public class ChargingStatusHandler extends MsgDecoderBase implements AttachHandler{

    private static final Set<Integer> SUPPORTED_TYPES = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    MachineTypeEnum.MH100.getMachineTypeId()
            ))
    );

    @Override
    public boolean support(Integer machineTypeId) {
        return SUPPORTED_TYPES.contains(machineTypeId);
    }

    @Override
    public void handle(LocationMsg ret, Map<Integer, AttachInfo> attachMap, Integer machineTypeId) {
        AttachInfo batteryInfo = attachMap.get(PacketConstant.ATTACH_ID_CHARGING_STATUS_F6);

        if (batteryInfo == null || batteryInfo.getInfoData() == null) {
            return;
        }
        byte[] infoData = batteryInfo.getInfoData();
        // 协议规定为 4 字节
        if (infoData.length >= 4) {
            // 第四字节
            byte fourthByte = infoData[3];
            // Bit0：充电器连接状态
            boolean isChargerConnected = (fourthByte & 0x01) == 1;
            if (isChargerConnected){
                ret.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS,LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_CHARGING);
            }else {
                ret.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS,LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_NOT_CHARGING);
            }
        }

    }
}
