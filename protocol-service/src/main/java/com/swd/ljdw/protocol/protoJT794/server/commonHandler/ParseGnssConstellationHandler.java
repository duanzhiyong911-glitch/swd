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
 * @date 2025/12/3
 * @description 卫星平均值 处理 0XDD
 **/
@Component
public class ParseGnssConstellationHandler extends MsgDecoderBase implements AttachHandler{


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

        AttachInfo satelliteAvg = attachMap.get(PacketConstant.SATELLITE_AVG_SNR);
        if (satelliteAvg != null) {
            byte[] data = satelliteAvg.getInfoData();
            if (data != null && data.length >= 4) {
                int gpsAvg     = parseIntFromBytes(data, 0, 1);
                int bdsAvg     = parseIntFromBytes(data, 1, 1);
                int glsAvg = parseIntFromBytes(data, 2, 1);
                int glonassAvg = parseIntFromBytes(data, 3, 1);
                ret.getExDataMap().put(LocationEumDef.GPS_SATELLITE_AVG, String.valueOf(gpsAvg));
                ret.getExDataMap().put(LocationEumDef.BDS_SATELLITE_AVG, String.valueOf(bdsAvg));
                ret.getExDataMap().put(LocationEumDef.GALILEO_SATELLITE_AVG, String.valueOf(glsAvg));
                ret.getExDataMap().put(LocationEumDef.GLONASS_SATELLITE_AVG, String.valueOf(glonassAvg));
            }
        }

    }
}
