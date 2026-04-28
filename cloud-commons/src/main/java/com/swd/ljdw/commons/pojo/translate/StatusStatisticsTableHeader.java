package com.swd.ljdw.commons.pojo.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.google.common.collect.Lists;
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
public enum StatusStatisticsTableHeader {
    /** 围栏报警详单 */
    State_Statistics(309),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 设备号(IMEI) */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    Statistics_Date(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 状态 */
    STATUS(61),
    /** 开始时间 */
    START_TIME(52),
    /** 开始位置 */
    START_LOCATION(218),
    /** 结束时间 */
    END_TIME(53),
    /** 结束位置 */
    END_LOCATION(219),
    /** 时长 */
    DURATION(230),
    /** 里程 */
    MILEAGE(216),
    /** 油耗 */
    FUEL_CONSUMPTION(TabelHeadersTranscodeConstant.FUEL_CONSUMPTION)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (StatusStatisticsTableHeader value : StatusStatisticsTableHeader.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    StatusStatisticsTableHeader(Integer transCode) {
        this.transCode = transCode;
    }

    public static List<String> getTableHeaders(){
        return Lists.newArrayList("State Statistics", "Device Name", "IMEI", "Statistics Date",
                "Serial number", "Status", "Start Time", "starting point", "End Time", "end point",
                "Duration", "Mileage", "Fuel Consumption");
    }
}
