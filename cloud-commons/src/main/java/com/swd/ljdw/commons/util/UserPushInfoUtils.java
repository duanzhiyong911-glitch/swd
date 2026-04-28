package com.swd.ljdw.commons.util;

import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @author lrk
 * @date 2025/10/14
 */
public class UserPushInfoUtils {

    public static boolean isOpen(Integer flag) {
        return Objects.equals(1, flag);
    }

    public static String joinFkIdAndFkIdType(Long fkId, Integer fkIdType) {
        return StringUtils.join(fkId, "_", fkIdType);
    }

}
