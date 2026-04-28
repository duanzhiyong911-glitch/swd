package com.swd.ljdw.device.util;

import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.PointTypeConstant;

public class PositionBusinessUtil {

    public static String pointTypeDesCustom(Integer machineType, Integer pointType) {
        if (!machineType.equals(MachineTypeID.S13B) && !machineType.equals(MachineTypeID.S05)) {
            return "";
        }
        if (PointTypeConstant.POINT_TYPE_GPS.equals(pointType) && machineType.equals(MachineTypeID.S13B)) {
            return "北斗定位";
        } else if (PointTypeConstant.POINT_TYPE_UNKOWN.equals(pointType)) {
            return "基站定位";
        }

        return "";
    }
}
