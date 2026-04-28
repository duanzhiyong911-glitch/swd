package com.swd.ljdw.alarm.util;

public class ACCUtil {
    /**
     * 简单判断ACC状态
     *
     * @return true if status contains char of "s=1"
     */
    public static Boolean getSimpleAcc(String exData) {
        if (StringUtil.isBlank(exData)) {
            return Boolean.FALSE;
        }
        String[] split = exData.split(";");
        for (String s : split) {
            if ("s=1".equals(s)) {
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }
}
