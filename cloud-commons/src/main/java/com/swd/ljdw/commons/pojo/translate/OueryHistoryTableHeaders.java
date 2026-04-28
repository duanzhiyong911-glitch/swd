package com.swd.ljdw.commons.pojo.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author zcone
 */
@Getter
public enum OueryHistoryTableHeaders {

    /** 跟踪详细信息统计 */
    TRACK_DETAILS_STATISTICS(TabelHeadersTranscodeConstant.TRACK_DETAILS_STATISTICS),
    /** 车牌号 */
    PLATE_NO(TabelHeadersTranscodeConstant.PLATE_NO),
    /** 总里程 */
    TOTAL_MILEAGE(TabelHeadersTranscodeConstant.TOTAL_MILEAGE),
    /** 总时间 */
    TOTAL_DATE(TabelHeadersTranscodeConstant.TOTAL_DATE),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 行驶时长 */
    DRIVING_TIME(TabelHeadersTranscodeConstant.DRIVING_TIME),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 定位时间 */
    POSITIONING_TIME(TabelHeadersTranscodeConstant.POSITIONING_TIME),
    /** 经度 */
    LONGITUDE(TabelHeadersTranscodeConstant.LONGITUDE),
    /** 纬度 */
    LATITUDE(TabelHeadersTranscodeConstant.LATITUDE),
    /** 速度 */
    SPEED(TabelHeadersTranscodeConstant.SPEED),
    /** 方向 */
    DIRECTION(TabelHeadersTranscodeConstant.DIRECTION),
    /** ACC状态 */
    ACC_STATISTICS(TabelHeadersTranscodeConstant.ACC_STATUS),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),
    /** 主油箱 */
    MAIN_FUEL_TANK(TabelHeadersTranscodeConstant.MAIN_FUEL_TANK),
    /** 副油箱 */
    SUB_FUEL_TANK(TabelHeadersTranscodeConstant.SUB_FUEL_TANK),
    /** 温度 */
    TEMPERATURE(TabelHeadersTranscodeConstant.TEMPERATURE),
    /** 湿度 */
    HUMIDITY(TabelHeadersTranscodeConstant.HUMIDITY),
    /** 定位模式 */
    POSITIONING_MODE(TabelHeadersTranscodeConstant.POSITIONING_MODE),

    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (OueryHistoryTableHeaders value : OueryHistoryTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    OueryHistoryTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
