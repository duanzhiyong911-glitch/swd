package com.swd.ljdw.device.constant;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description ExportStaParamEnum
 * @Author wangyi
 * @Date 2024-10-14
 */
@Getter
public enum ExportStaParamEnum {
    TOTAL_MILEAGE("0","Total mileage","总里程", TabelHeadersTranscodeConstant.TOTAL_MILEAGE.toString()),
    TOTAL_OVERSPEED("1","Total Overspeed(times)","总计超速(次)", TabelHeadersTranscodeConstant.TOTAL_OVERSPEED_TIMES.toString()),
    TOTAL_STOP("2","Total Stop(times)","总计停留(次)", TabelHeadersTranscodeConstant.TOTAL_STOP_TIMES.toString()),
    FUEL_CONSUMPTION("3","Fuel Consumption","油耗", TabelHeadersTranscodeConstant.FUEL_CONSUMPTION.toString()),
    AVERAGE_FUEL_CONSUMPTION("4","Average Fuel Consumption","平均油耗", TabelHeadersTranscodeConstant.AVERAGE_FUEL_CONSUMPTION.toString()),
    FUEL_TIMES("5","Fuel Times","加油次数", TabelHeadersTranscodeConstant.FUEL_TIMES.toString()),
    FUEL_TOTAL("6","Fuel Total","加油总量", TabelHeadersTranscodeConstant.FUEL_TOTAL.toString()),
    FUEL_THEFT_TIMES("7","Fuel theft times","偷油次数", TabelHeadersTranscodeConstant.FUEL_THEFT_TIMES.toString()),
    THEFT_FUEL_TOTAL("8","Theft fuel total","偷油总量", TabelHeadersTranscodeConstant.THEFT_FUEL_TOTAL.toString()),
    FUEL_OVERVIEW("9","Oil volume analysis","油量分析", TabelHeadersTranscodeConstant.OIL_VOLUME_ANALYSIS.toString()),
    SHARP_TURN("10","sharp turn","急转弯", TabelHeadersTranscodeConstant.SHARP_TURN.toString()),
    RAPID_ACCELERATION("11","Rapid acceleration","急加速", TabelHeadersTranscodeConstant.RAPID_ACCELERATION.toString()),
    RAPID_DECELERATION("12","Rapid deceleration","急减速", TabelHeadersTranscodeConstant.RAPID_DECELERATION.toString()),
    ;
    
    public static final Map<String, String> stateParamMap = new HashMap<>();
    
    private String index;
    private String enTitle;
    private String cnTitle;
    private String transcode;
    
    ExportStaParamEnum(String index, String enTitle, String cnTitle, String transcode) {
        this.index = index;
        this.enTitle = enTitle;
        this.cnTitle = cnTitle;
        this.transcode = transcode;
    }
    
    static {
        for (ExportStaParamEnum state : ExportStaParamEnum.values()) {
            stateParamMap.put(state.getIndex(), state.getTranscode());
        }
    }
}
