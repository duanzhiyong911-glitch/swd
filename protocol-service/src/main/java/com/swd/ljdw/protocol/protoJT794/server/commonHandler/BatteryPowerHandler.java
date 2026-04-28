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
 * 0x56  内部电池电量解析
 **/
@Component
public class BatteryPowerHandler  extends MsgDecoderBase implements AttachHandler{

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
        AttachInfo batteryInfo = attachMap.get(PacketConstant.ATTACH_ID_BATTERY_POWER_56);
        //判空校验
        if (batteryInfo == null || batteryInfo.getInfoData() == null) {
            return;
        }
        byte[] infoData = batteryInfo.getInfoData();
        int length = infoData.length;

        // 字节 1：电量等级 (0-10)
        if (length >= 1) {
            // int batteryLevel = infoData[0] & 0xFF;

            // 字节 2：电量百分比 (1-100)
            if (length >= 2) {
                int batteryPercent = infoData[1] & 0xFF;
                if (batteryPercent <= 100) {
                    ret.getExDataMap().put(LocationEumDef.Ext_Power_Percent, String.valueOf(batteryPercent));
                }
            }
        }
    }
}
