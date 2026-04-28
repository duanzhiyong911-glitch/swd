package com.swd.ljdw.function.pack.enums;

/**
 * @author zzc
 * @Date: 2021/10/20 11:56
 * @description:
 */
public enum PointTypeEnum {
    UKNOW(0, "未定位"),
    GPS(1, "GPS定位"),
    BEIDOU(2, "北斗定位"),
    CELL(3, "基站定位"),
    WIFI(4, "WIFI定位"),
    DIFFERENTIAL(5, "差分定位");

    private String name;
    private Integer code;

    PointTypeEnum(Integer code, String name){
        this.code = code;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
}
