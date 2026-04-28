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
public enum FleetQueryHistoryTableHeaders {
    /** 轨迹回放 */
    Historical_track(303),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** IMEI */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 总里程 */
    TOTAL_MILEAGE(TabelHeadersTranscodeConstant.TOTAL_MILEAGE),
    /** 统计范围 */
    Scope_of_statistics(304),
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    DATE(TabelHeadersTranscodeConstant.DATE),
    /** 经度 */
    LONGITUDE(TabelHeadersTranscodeConstant.LONGITUDE),
    /** 纬度 */
    LATITUDE(TabelHeadersTranscodeConstant.LATITUDE),
    /** 方向 */
    DIRECTION(300),
    /** 速度 */
    SPEED(TabelHeadersTranscodeConstant.SPEED),
    /** 定位方式 */
    Positioning_mode(305),
    /** 里程 */
    Cumulative_mileage(216),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (FleetQueryHistoryTableHeaders value : FleetQueryHistoryTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    FleetQueryHistoryTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
