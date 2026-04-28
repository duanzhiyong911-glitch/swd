package com.swd.ljdw.device.enums;

public enum ResultMsgEnum {
    SUCCESSFUL_OPERATION("91000","91000", "操作成功", 1),
    FAILED_OPERATION("91001","91001", "操作失败", 1),
    UNSURPORTED_MACHINE_TYPE("-166", "10077", "不支持此设备型号", 1)
    ;

    private String old_code;
    private String code;
    private String msg;
    private Integer type;

    ResultMsgEnum(String old_code, String code, String msg, Integer type) {
        this.old_code = old_code;
        this.code = code;
        this.msg = msg;
        this.type = type;
    }

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public Integer getType() {
        return this.type;
    }

    public String getOldCode() {
        return this.old_code;
    }
}
