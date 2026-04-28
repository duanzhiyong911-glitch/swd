package com.swd.ljdw.protocol.protoJT794.server.commonHandler;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.protoJT794.common.PacketConstant;
import com.swd.ljdw.protocol.protoJT794.entity.AttachInfo;
import com.swd.ljdw.protocol.protoJT794.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoJT794.enums.GmsSignalLevel;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author xJh
 * @date 2025/12/3
 * 0X30 信号强度
 * 0X31 卫星个数
 **/
@Component
public class SignalHandler extends MsgDecoderBase implements AttachHandler {

    private static final Set<Integer> SUPPORTED_TYPES = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    MachineTypeEnum.R12LC.getMachineTypeId()
            ))
    );

    @Override
    public boolean support(Integer machineTypeId) {
        return SUPPORTED_TYPES.contains(machineTypeId);
    }

    @Override
    public void handle(LocationMsg ret, Map<Integer, AttachInfo> attachMap, Integer machineTypeId) {
        AttachInfo gmsSignalLevel = attachMap.get(PacketConstant.GMS_SIGNAL_LEVEL);
        if (gmsSignalLevel!=null && gmsSignalLevel.getInfoData().length>=1){
            int gmsSignalLevelInfo = parseIntFromBytes(gmsSignalLevel.getInfoData(), 0, 1);
            String signalLevel = GmsSignalLevel.getLevelByValue(gmsSignalLevelInfo);
            ret.getExDataMap().put(LocationEumDef.GMS_SIGNAL_LEVEL, signalLevel);
        }
        AttachInfo overallCnt = attachMap.get(PacketConstant.GNSS_SATELLITE_CNT);
        if (overallCnt!=null && overallCnt.getInfoData().length>=1){
            int overallCntInfo = parseIntFromBytes(overallCnt.getInfoData(), 0, 1);
            ret.getExDataMap().put(LocationEumDef.GNSS_SATELLITE_CNT, String.valueOf(overallCntInfo));
        }

    }
}
