package com.swd.ljdw.device.constant;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum ExportRealTimeParamEnum {
    /**
     *
     */
    UPLOAD_TIME("8","upload time","上传时间", TabelHeadersTranscodeConstant.UPLOAD_TIME.toString()),
    LOCATION_STATE("9","positioning state","定位状态", TabelHeadersTranscodeConstant.POSITIONING_STATE.toString()),
    LOCATE_MODE("10","Positioning method","定位方式", TabelHeadersTranscodeConstant.POSITIONING_METHOD.toString()),
    SIGNAL_STRENGTH("11","signal strength","信号强弱", TabelHeadersTranscodeConstant.SIGNAL_STRENGTH.toString()),
    SPEED("12","Speed","速度", TabelHeadersTranscodeConstant.SPEED.toString()),
    ALARM_TYPE("13","Alert Type","报警类型", TabelHeadersTranscodeConstant.ALERT_TYPE.toString()),
    ACC_STATUS("14","ACC Status","ACC状态", TabelHeadersTranscodeConstant.ACC_STATUS.toString()),
    TODAY_S_MILEAGE("15","Mileage today","今日里程", TabelHeadersTranscodeConstant.MILEAGE_TODAY.toString()),
    TEMPERATURE("16","Temperature","温度", TabelHeadersTranscodeConstant.TEMPERATURE.toString()),
    LONGITUDE("17","longitude","经度", TabelHeadersTranscodeConstant.LONGITUDE.toString()),
    LATITUDE("18","latitude","纬度", TabelHeadersTranscodeConstant.LATITUDE.toString()),
    LOCATION("19","Address","地址", TabelHeadersTranscodeConstant.ADDRESS.toString()),
    ;

    public static final Map<String, String> stateParamMap = new HashMap<>();

    private String index;
    private String enTitle;
    private String cnTitle;
    private String transcode;

    ExportRealTimeParamEnum(String index, String enTitle, String cnTitle, String transcode) {
        this.index = index;
        this.enTitle = enTitle;
        this.cnTitle = cnTitle;
        this.transcode = transcode;
    }

    static {
        for (ExportRealTimeParamEnum state : ExportRealTimeParamEnum.values()) {
            stateParamMap.put(state.getIndex(), state.getTranscode());
        }
    }
}

