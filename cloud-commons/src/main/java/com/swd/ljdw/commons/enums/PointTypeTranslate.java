package com.swd.ljdw.commons.enums;

import com.swd.ljdw.commons.constant.PointTypeConstant;
import com.swd.ljdw.commons.pojo.translate.OueryHistoryTableHeaders;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * @author zcone
 */
@Getter
@AllArgsConstructor
public enum PointTypeTranslate {
    /**
     * 未定位
     */
    POINT_TYPE_UNKOWN(PointTypeConstant.POINT_TYPE_UNKOWN,615),
    /**
     * GPS定位
     */
    POINT_TYPE_GPS(PointTypeConstant.POINT_TYPE_GPS,611),
    /**
     * 基站定位
     */
    POINT_TYPE_CELL(PointTypeConstant.POINT_TYPE_CELL,612),
    /**
     * WIFI定位
     */
    POINT_TYPE_WIFI(PointTypeConstant.POINT_TYPE_WIFI,613),
    /**
     * 北斗定位
     */
    POINT_TYPE_EBIDOU(PointTypeConstant.POINT_TYPE_EBIDOU,614),
    /**
     * 差分定位
     */
    POINT_TYPE_DIFFERENTIAL(PointTypeConstant.POINT_TYPE_DIFFERENTIAL, 616);


    private final Integer type;
    private final Integer transCode;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (PointTypeTranslate value : PointTypeTranslate.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }
    public static Integer getTransCodeByType(Integer type) {
        for (PointTypeTranslate alarmTypeTranslate : PointTypeTranslate.values()) {
            if (Objects.equals(alarmTypeTranslate.getType(), type)) {
                return alarmTypeTranslate.getTransCode();
            }
        }
        return POINT_TYPE_UNKOWN.getTransCode();
    }

    /**
     * 未定位类型
     */
    public static boolean isUnknown (Integer type) {

        return Objects.equals(POINT_TYPE_UNKOWN.getTransCode(), getTransCodeByType(type));
    }


}
