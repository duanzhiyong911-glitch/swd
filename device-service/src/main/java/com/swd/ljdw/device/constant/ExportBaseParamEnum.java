package com.swd.ljdw.device.constant;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum ExportBaseParamEnum {
    /**
     *
     */
    DEVICE_NAME("0","Device Name","设备名称", TabelHeadersTranscodeConstant.DEVICE_NAME.toString()),
    IMEI("1","IMEI","IMEI", TabelHeadersTranscodeConstant.IMEI.toString()),
    DEVICE_TYPE("2","Machine Type","设备类型", TabelHeadersTranscodeConstant.MACHINE_TYPE.toString()),
    OWNING_ACCOUNT("3","account number","所属客户", TabelHeadersTranscodeConstant.ENT_NAME.toString()),
    LICENSE_PLATE_NUMBER("4","Plate Number","车牌号", TabelHeadersTranscodeConstant.PLATE_NO.toString()),
    SIM_CARD_NUMBER("5","SIM card number","SIM卡号码", TabelHeadersTranscodeConstant.SIM_CARD.toString()),
    ICCID("6","ICCID","ICCID", TabelHeadersTranscodeConstant.ICCID.toString()),
    SIM_CARD_STATUS("7","SIM card status","SIM卡状态", TabelHeadersTranscodeConstant.SIM_CARD_STATUS.toString()),
    SALE_TIME("8","Sale Time","销售时间", TabelHeadersTranscodeConstant.SALE_TIME.toString()),
    ACTIVATION_TIME("9","Activation Date","激活时间", TabelHeadersTranscodeConstant.ACTIVE_TIME.toString()),
    PLATFORM_EXPIRATION("10","Platform expiration time","平台到期时间", TabelHeadersTranscodeConstant.PLATFORM_EXPIRED_TIME.toString()),
    USER_EXPIRATION("11","User expiration time","用户到期时间", TabelHeadersTranscodeConstant.CUSTOMER_EXPIRED_TIME.toString()),
    EQUIPMENT_REMARKS("12","Remarks","设备备注", TabelHeadersTranscodeConstant.REMARKS.toString()),
    CONTACT_NUMBER("13","DriverTel","联系人电话", TabelHeadersTranscodeConstant.DRIVERTEL.toString()),
    ;

    public static final Map<String, String> baseParamMap = new HashMap<>();
    private String index;
    private String enTitle;
    private String cnTitle;
    private String transcode;


    ExportBaseParamEnum(String index, String enTitle, String cnTitle, String transcode) {
        this.index = index;
        this.enTitle = enTitle;
        this.cnTitle = cnTitle;
        this.transcode = transcode;
    }

    static {
        for (ExportBaseParamEnum state : ExportBaseParamEnum.values()) {
            baseParamMap.put(state.getIndex(), state.getTranscode());
        }
    }
}
