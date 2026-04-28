package com.swd.ljdw.alarm.constant.traslate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2023/9/12
 */
@Getter
public enum DriveDataTableHeaders {
    /** 驾驶行为统计 */
    DRIVING_BEHAVIOR_STATISTICS(13),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 急转弯 */
    SHARP_TURN(6),
    /** 急加速 */
    ACCELERATION(8),
    /** 急减速 */
    SLOW_DOWN(10),
    /** 车牌号 */
    PLATE_NO(TabelHeadersTranscodeConstant.PLATE_NO),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 驾驶行为 */
    DRIVING_BEHAVIOR(11),
    /** 定位时间 */
    POSITIONING_TIME(12),
    /** 速度 */
    SPEED(TabelHeadersTranscodeConstant.SPEED),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS)
    ;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (DriveDataTableHeaders value : DriveDataTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    // TODO 翻译编码
    private final Integer transCode;

    DriveDataTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
