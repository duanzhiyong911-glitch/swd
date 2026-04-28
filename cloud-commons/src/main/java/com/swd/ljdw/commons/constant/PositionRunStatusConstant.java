package com.swd.ljdw.commons.constant;

import java.util.Objects;

/**
 * @author zcone
 */
public class PositionRunStatusConstant {

    /** 未定位 */
    public static final Integer UN_POINT = 0;
    /** 静止 */
    public static final Integer STATIC = 1;
    /** 运动 */
    public static final Integer RUN = 2;
    /** 超速 */
    public static final Integer OVER_SPEED = 3;
    /** 怠速 */
    public static final Integer IDLE = 4;

    /*
     * 根据车辆状态转换运行状态
     * carStatus:车辆状态 0 静止 1 运动
     */
    public static Integer fromCarStatus(Integer preRunStatus, Integer carStatus) {
        return Objects.isNull(carStatus) ? preRunStatus : (carStatus + 1);
    }
}
