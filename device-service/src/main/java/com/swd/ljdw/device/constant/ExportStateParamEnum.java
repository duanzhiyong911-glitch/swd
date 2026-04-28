package com.swd.ljdw.device.constant;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum ExportStateParamEnum {
    /**
     *
     */
    GROUP_NAME("0","Group Name","分组名称", TabelHeadersTranscodeConstant.GROUP_NAME.toString()),
    ELECTRICAL_INFORMATION("3","Last battery information","最后一次电量信息", TabelHeadersTranscodeConstant.LAST_BATTERY_INFORMATION.toString()),
    VOLTAGE_INFORMATION("4","Last voltage information","最后一次电压信息", TabelHeadersTranscodeConstant.LAST_VOLTAGE_INFORMATION.toString()),
    CARD_EXPIRATION_TIME("7","SIM Card Expiry Time","SIM卡到期时间", TabelHeadersTranscodeConstant.SIM_CARD_EXPIRATION_TIME.toString()),
    VEHICLE_STATE("5","Device status","设备状态", TabelHeadersTranscodeConstant.DEVICE_STATUS.toString()),
    STATUS_VALUE("6","Keep Status Time","保持状态时间", TabelHeadersTranscodeConstant.KEEP_STATUS_TIME.toString()),
    NEAREST_SIGNAL_TIME("1","Last Signal Time","最后一次信号时间", TabelHeadersTranscodeConstant.LAST_SIGNAL_TIME.toString()),
    LAST_POSITIONING_TIME("2","Last Positioning Time","最后一次定位时间", TabelHeadersTranscodeConstant.LAST_POSITIONING_TIME.toString()),
    ;

    public static final Map<String, String> stateParamMap = new HashMap<>();

    private String index;
    private String enTitle;
    private String cnTitle;
    private String transcode;

    ExportStateParamEnum(String index, String enTitle, String cnTitle, String transcode) {
        this.index = index;
        this.enTitle = enTitle;
        this.cnTitle = cnTitle;
        this.transcode = transcode;
    }

    static {
        for (ExportStateParamEnum state : ExportStateParamEnum.values()) {
            stateParamMap.put(state.getIndex(), state.getTranscode());
        }
    }
}

