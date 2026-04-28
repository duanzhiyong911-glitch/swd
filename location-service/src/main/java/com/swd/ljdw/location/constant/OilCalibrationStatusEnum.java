package com.swd.ljdw.location.constant;

/**
 * 油箱校准状态
 **/
public enum OilCalibrationStatusEnum {
    NOT_CALIBRATED(0, "未校准"),
    CALIBRATED(1, "已校准"),
    ;

    private Integer status;
    private String desc;

    public Integer getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    OilCalibrationStatusEnum(Integer type, String desc) {
        this.status = type;
        this.desc = desc;
    }
}
