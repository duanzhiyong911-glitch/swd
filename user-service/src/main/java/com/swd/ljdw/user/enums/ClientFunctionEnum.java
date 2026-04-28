package com.swd.ljdw.user.enums;
/**
 * @Description 功能
 * @Author ldy
 * @Since 2022/11/15 10:28
 */
public enum ClientFunctionEnum {

    FUNCTION_LOCUS("***", "里程轨迹"),

    FUNCTION_SHARE("***", "分享管理"),

    FUNCTION_GEOKEY("***", "geoKey"),

    FUNCTION_PROPERTY("***", "资产管理"),

    FUNCTION_VOICE("***", "录音"),
    ;

    private String code;

    private String msg;

    ClientFunctionEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
