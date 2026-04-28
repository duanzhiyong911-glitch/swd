package com.swd.ljdw.commons.util;

import com.swd.ljdw.commons.enums.BluetoothBizType;

import java.util.Objects;

/**
 * @author lrk
 * @date 2025/11/26
 */
public class BluetoothUtils {

    public static  BluetoothBizType getDoorContactBluetoothBizType(Integer doorContactNumber) {
        if (Objects.equals(doorContactNumber, 1)) {
            return BluetoothBizType.DOOR_CONTACT_1;
        }
        if (Objects.equals(doorContactNumber, 2)) {
            return BluetoothBizType.DOOR_CONTACT_2;
        }
        return null;
    }

}
