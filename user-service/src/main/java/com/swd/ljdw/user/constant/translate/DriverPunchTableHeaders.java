package com.swd.ljdw.user.constant.translate;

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
public enum DriverPunchTableHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 司机名称 */
    DRIVER_NAME(TabelHeadersTranscodeConstant.DRIVER_NAME),
    /** 司机卡号 */
    CARD_NUMBER(TabelHeadersTranscodeConstant.DRIVER_NUMBER),
    /** 车辆名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.VEHICLE_NAME),
    /** 设备归属 */
    DEVICE_BELONG_NAME(TabelHeadersTranscodeConstant.DEVICE_BELONG_NAME),
    /** 打卡方式 */
    PUNCH_METHOD(TabelHeadersTranscodeConstant.PUNCH_METHOD),
    /** 打卡状态 */
    PUNCH_STATUS(TabelHeadersTranscodeConstant.PUNCH_STATUS),
    /** 打卡时间 */
    PUNCH_TIME(TabelHeadersTranscodeConstant.PUNCH_TIME),
    /** 打卡地址 */
    PUNCH_ADDRESS(TabelHeadersTranscodeConstant.PUNCH_ADDRESS),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),
    /** 退卡方式 */
    WITHDRAWAL_METHOD(TabelHeadersTranscodeConstant.WITHDRAWAL_METHOD),
    /** 退卡状态 */
    WITHDRAWAL_STATUS(TabelHeadersTranscodeConstant.WITHDRAWAL_STATUS),
    /** 退卡时间 */
    WITHDRAWAL_TIME(TabelHeadersTranscodeConstant.WITHDRAWAL_TIME),
    /** 退卡地址 */
    WITHDRAWAL_ADDRESS(TabelHeadersTranscodeConstant.WITHDRAWAL_ADDRESS),
    /** 时长*/
    DURATION(TabelHeadersTranscodeConstant.DURATION),
    /** 行驶里程 */
    DRIVING_MILEAGE(TabelHeadersTranscodeConstant.DRIVING_MILEAGE),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (DriverPunchTableHeaders value : DriverPunchTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    DriverPunchTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
