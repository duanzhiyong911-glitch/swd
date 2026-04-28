package com.swd.ljdw.location.entity.dto.qimen;

public class ApiCommonResp {
    /**
     * 一级错误码
     */
    private Integer code;
    /**
     * 一级错误信息
     */
    private String message;
    /**
     * 响应失败出参判断条件
     */
    private String flag;
    /**
     * 二级错误码
     */
    private String sub_code;
    /**
     * 二级错误信息
     */
    private String sub_message;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public String getSub_code() {
        return sub_code;
    }

    public void setSub_code(String sub_code) {
        this.sub_code = sub_code;
    }

    public String getSub_message() {
        return sub_message;
    }

    public void setSub_message(String sub_message) {
        this.sub_message = sub_message;
    }
}
