package com.swd.ljdw.device.constant.translate;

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
public enum CarMaintenanceTableHeaders {
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 客户 */
    CUSTOMER(30),
    /** 设备号(IMEI) */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 下次保养里程 */
    NEXT_MAINTENANCE_MILEAGE(80),
    /** 下次保养时间 */
    NEXT_MAINTENANCE_TIME(81),
    /** 当前里程 */
    CURRENT_MILEAGE(82),
    /** 更新时间 */
    UPDATE_TIME(83),
    /** 创建时间 */
    CREATE_TIME(84),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (CarMaintenanceTableHeaders value : CarMaintenanceTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    CarMaintenanceTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
