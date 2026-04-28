package com.swd.ljdw.commons.enums;

import com.swd.ljdw.commons.constant.PositionEumDef;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;

/**
 * 油电状态枚举
 *
 * @author lrk
 * @date 2025/12/25
 */
@Getter
@AllArgsConstructor
public enum SatelliteCommunicationStatusEnum {

    UNKNOWN("-1", 481),

    /**
     * 蜂窝网络
     */
    CELLULAR_NETWORKS(PositionEumDef.CELLULAR_NETWORKS, 1426),

    /**
     * 卫星通讯
     */
    SATELLITE_COMMUNICATIONS(PositionEumDef.SATELLITE_COMMUNICATIONS, 60090);

    private final String type;
    private final Integer transCode;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (SatelliteCommunicationStatusEnum value : SatelliteCommunicationStatusEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static Integer getTransCodeByType(String type) {
        return Arrays.stream(SatelliteCommunicationStatusEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(UNKNOWN)
                .getTransCode();
    }
}
