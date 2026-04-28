package com.swd.ljdw.protocol.constant;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.swd.ljdw.protocol.constant.MachineTypeEnum.*;
import static com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant.*;

public class CommandFilterHandler {
    /**
     * 无需过滤设备类型
     */
    public static final List<MachineTypeEnum> notFilterTypeList = new ArrayList<>(Arrays.asList(G431, G612, G481X, G481Z, G481D, G432, G430, G440, G710, G611, G511,G612A,S18L,S18LX,S18LZ,S18LQ,S18LP,
            CD71,PD11));

    /**
     * 无需过滤指令队列
     */
    public static final List<String> notFilterCommandList = new ArrayList<>(Arrays.asList(G431_VCR_OFF, G431_VCR_ON, G431_MANUAL_RECORDING, G430_VCR_ON, G430_VCR_OFF,
            G430_CONTINUOUS_RECORDING_ON, G430_CONTINUOUS_RECORDING_OFF, G430_MANUAL_RECORDING,G612A_CONTINUOUS_RECORDING_ON,LOCATION_IMMEDIATE,PARAMS));

    /**
     * 判断是否时无需过滤的指令
     *
     * @param machineTypeId
     * @param controlName
     * @return
     */
    public static boolean isNotFilterCommand(Integer machineTypeId, String controlName) {
        for (MachineTypeEnum machineTypeStr : notFilterTypeList) {
            if (machineTypeStr.equalByMachineId(machineTypeId) && notFilterCommandList.contains(controlName)) {
                return true;
            }
        }
        return false;
    }
}
