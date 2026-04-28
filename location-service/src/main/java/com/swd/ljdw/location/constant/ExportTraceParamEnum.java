package com.swd.ljdw.location.constant;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum ExportTraceParamEnum {
    /**
     * 轨迹回放导出
     */
    TRACK_DETAILS_STATISTICS("0","Track details statistics","轨迹详情导出", TabelHeadersTranscodeConstant.TRACK_DETAILS_STATISTICS),
    PLATE_NO("1","Plate No.","车牌号码", TabelHeadersTranscodeConstant.PLATE_NO),
    TOTAL_MILEAGE("2","Total mileage","总里程", TabelHeadersTranscodeConstant.TOTAL_MILEAGE),
    TOTAL_TIME("3","Total time","总时间", TabelHeadersTranscodeConstant.TOTAL_DATE),
    STATISTICAL_PERIOD("4","Statistical period","统计时段", TabelHeadersTranscodeConstant.STATISTICS_DATE),
    EXPORT_TIME("5","Export time","导出时间", TabelHeadersTranscodeConstant.DRIVING_TIME),
    DRIVING_TIME("6","Driving time","驾驶时长", TabelHeadersTranscodeConstant.TABULATION_TIME),

    SERIAL_NUMBER("7","Serial number","序号", TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    POSITIONING_TIME("8","Positioning time","定位时间", TabelHeadersTranscodeConstant.POSITIONING_TIME),
    LONGITUDE("9","longitude","经度", TabelHeadersTranscodeConstant.LONGITUDE),
    LATITUDE("10","latitude","纬度", TabelHeadersTranscodeConstant.LATITUDE),
    SPEED("11","Speed","速度", TabelHeadersTranscodeConstant.SPEED),
    DIRECTION("12","direction","方向", TabelHeadersTranscodeConstant.DIRECTION),
    ACC("13","ACC","ACC", TabelHeadersTranscodeConstant.ACC_STATUS),
    LOCATION("14","Location","位置", TabelHeadersTranscodeConstant.ADDRESS),
    MAIN_FUEL_TANK("15","Main Fuel Tank","主油箱", TabelHeadersTranscodeConstant.MAIN_FUEL_TANK),
    SUB_FUEL_TANK("16","Auxiliary Tank","副油箱", TabelHeadersTranscodeConstant.SUB_FUEL_TANK),
    TEMPERATURE("17","Temperature","温度", TabelHeadersTranscodeConstant.TEMPERATURE),
    HUMIDITY("18","Humidity","湿度", TabelHeadersTranscodeConstant.HUMIDITY),
    POSITIONING_MODE("19","Positioning mode","定位模式", TabelHeadersTranscodeConstant.POSITIONING_MODE),
    ;

    public static final Map<String, String> traceParamMap = new HashMap<>();

    public static final Map<String, Integer> traceParamTransCodeMap = new HashMap<>();
    private String index;
    private String enTitle;
    private String cnTitle;
    private Integer transCode;


    ExportTraceParamEnum(String index, String enTitle, String cnTitle,Integer transCode) {
        this.index = index;
        this.enTitle = enTitle;
        this.cnTitle = cnTitle;
        this.transCode = transCode;
    }

    static {
        for (ExportTraceParamEnum state : ExportTraceParamEnum.values()) {
            traceParamMap.put(state.getIndex(), state.getEnTitle());
            traceParamTransCodeMap.put(state.getIndex(), state.getTransCode());
        }
    }
}
