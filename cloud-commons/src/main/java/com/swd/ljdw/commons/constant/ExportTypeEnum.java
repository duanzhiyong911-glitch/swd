package com.swd.ljdw.commons.constant;

/**
 * 导出任务类型
 */
public enum ExportTypeEnum {
    /**
     *
     */
    Base_Export(0,"基础字段导出"),
    REAL_TIME_Export(1,"实时字段导出"),
    STA_Export(2,"统计字段导出"),
    ;
    private Integer type;
    private String desc;

    ExportTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }
}
