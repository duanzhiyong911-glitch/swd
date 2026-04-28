package com.swd.ljdw.device.constant.translate;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.device.constant.DistributorDeviceFieldName;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2024/3/5
 */
@Getter
public enum DistributorDeviceHeaders {
    /** 所属客户 */
    ENT_NAME(TabelHeadersTranscodeConstant.ENT_NAME, DistributorDeviceFieldName.ENT_NAME),
    /** 设备名称 */
    MACHINE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME, DistributorDeviceFieldName.MACHINE_NAME),
    /** imei */
    IMEI(TabelHeadersTranscodeConstant.IMEI, DistributorDeviceFieldName.IMEI),
    /** SIM号码 */
    SIM_NO(TabelHeadersTranscodeConstant.SIM_CARD, DistributorDeviceFieldName.SIM_NO),
    /** ICCID */
    ICCID(TabelHeadersTranscodeConstant.ICCID, DistributorDeviceFieldName.ICCID),
    /** 车牌号 */
    CAR_NO(TabelHeadersTranscodeConstant.PLATE_NO, DistributorDeviceFieldName.CAR_NO),
    /** 型号 */
    MACHINE_TYPE(TabelHeadersTranscodeConstant.MACHINE_TYPE, DistributorDeviceFieldName.MACHINE_TYPE),
    /** 状态 */
    STATE(TabelHeadersTranscodeConstant.STATE, DistributorDeviceFieldName.STATE),
    /** 服务版本 */
    SERVICE_VER(TabelHeadersTranscodeConstant.SERVICE_VER, DistributorDeviceFieldName.SERVICE_VER),
    /** 版本类型 */
    VERSION_TYPE(TabelHeadersTranscodeConstant.VERSION_TYPE, DistributorDeviceFieldName.VERSION_TYPE),
    /** 导入时间 */
    JOIN_TIME(TabelHeadersTranscodeConstant.JOIN_TIME, DistributorDeviceFieldName.JOIN_TIME),
    /** 销售时间 */
    SALE_TIME(TabelHeadersTranscodeConstant.SALE_TIME, DistributorDeviceFieldName.SALE_TIME),
    /** 到期时间 */
    EXPIRE_TIME(TabelHeadersTranscodeConstant.EXPIRE_TIME, DistributorDeviceFieldName.EXPIRE_TIME),
    /** 用户到期 */
    CUSTOMER_EXPIRED_TIME(TabelHeadersTranscodeConstant.CUSTOMER_DUE, DistributorDeviceFieldName.CUSTOMER_EXPIRED_TIME),
    /** 宠物名称 */
    PET_NAME(TabelHeadersTranscodeConstant.PET_NAME, DistributorDeviceFieldName.PET_NAME),
    /** 里程 */
    MILEAGE(TabelHeadersTranscodeConstant.MILEAGE, DistributorDeviceFieldName.MILEAGE),
    /** 电压 */
    VOLTAGE(TabelHeadersTranscodeConstant.VOLTAGE, DistributorDeviceFieldName.VOLTAGE),
    /** 超速阈值 */
    SPEED_THRESHOLD(TabelHeadersTranscodeConstant.SPEED_THRESHOLD, DistributorDeviceFieldName.SPEED_THRESHOLD),
    /** 激活时间 */
    ACTIVE_TIME(TabelHeadersTranscodeConstant.ACTIVE_TIME, DistributorDeviceFieldName.ACTIVE_TIME),
    /** 油耗 */
    FUEL_CONSUMPTION(TabelHeadersTranscodeConstant.FUEL_CONSUMPTION, DistributorDeviceFieldName.FUEL_CONSUMPTION),
    /** 温度 */
    TEMPERATURE(TabelHeadersTranscodeConstant.TEMPERATURE, DistributorDeviceFieldName.TEMPERATURE),
    /** 图标 */
    ICON(TabelHeadersTranscodeConstant.ICON, DistributorDeviceFieldName.ICON),
    /** 最后位置 */
    LAST_POSITION(TabelHeadersTranscodeConstant.LAST_POSITION, DistributorDeviceFieldName.LAST_POSITION),
    /** 分组 */
    GROUP(TabelHeadersTranscodeConstant.GROUP, DistributorDeviceFieldName.GROUP),
    /** 备注 */
    REMARK(TabelHeadersTranscodeConstant.REMARK, DistributorDeviceFieldName.REMARK),
    /** 经销商备注 */
    AGENT_REMARK(TabelHeadersTranscodeConstant.REMARK, DistributorDeviceFieldName.AGENT_REMARK),
    ;
    public static final List<Integer> TRANS_CODE_LIST;
    public static final List<String> FIELD_NAME_LIST;

    // region 单位
    public static final String KILOMETRE = "km";
    public static final String MILE = "mi";
    public static final String VOLT = "V";
    public static final String KILOMETRES_PRE_HOUR = "km/h";
    public static final String MILES_PRE_HOUR = "mi/h";
    public static final String LITERS_PER_100_KILOMETERS = "L/100km";
    public static final String DEGREES_OF_CELSIUS = "°C";
    // endregion

    static {
        List<Integer> transCodeList = new LinkedList<>();
        List<String> fieldNameList = new LinkedList<>();
        for (DistributorDeviceHeaders value : DistributorDeviceHeaders.values()) {
            transCodeList.add(value.getTransCode());
            fieldNameList.add(value.getFieldName());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(transCodeList);
        FIELD_NAME_LIST = Collections.unmodifiableList(fieldNameList);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;
    private final String fieldName;

    DistributorDeviceHeaders(Integer transCode, String fieldName) {
        this.transCode = transCode;
        this.fieldName = fieldName;
    }

    public static DistributorDeviceHeaders getByFieldName(String fieldName) {
        for (DistributorDeviceHeaders value : DistributorDeviceHeaders.values()) {
            if (value.getFieldName().equals(fieldName)) {
                return value;
            }
        }
        throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
    }
}
