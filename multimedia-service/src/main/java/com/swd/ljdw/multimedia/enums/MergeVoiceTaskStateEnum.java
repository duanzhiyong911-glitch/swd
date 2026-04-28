package com.swd.ljdw.multimedia.enums;

public enum MergeVoiceTaskStateEnum {

    TO_BE_EXECUTED(0,"待执行"),
    EXECUTION(1,"执行中"),
    EXECUTION_FAILED(2,"执行失败"),
    THE_EXECUTION_WAS_SUCCESSFUL(3,"执行成功"),
    CANCELED(4,"已取消");


    private Integer state;
    private String desc;



    MergeVoiceTaskStateEnum(Integer state, String desc) {
        this.state = state;
        this.desc = desc;
    }

    public Integer getState() {
        return state;
    }

    public String getDesc() {
        return desc;
    }
}
