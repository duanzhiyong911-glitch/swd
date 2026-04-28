package com.swd.ljdw.device.convertor;

import java.util.Objects;

/**
 * @author Jaffer
 */
public class BooleanToIntConvertor {

    public static Integer booleanToInt(Boolean bool) {
        if (Objects.isNull(bool)) {
            return null;
        }
        return Objects.equals(bool, Boolean.TRUE)? 1 : 0;
    }

    public static Boolean intToBoolean(Integer integer) {
        if (Objects.isNull(integer)) {
            return null;
        }
        return integer == 1 ? Boolean.TRUE : Boolean.FALSE;
    }


}
