package com.swd.ljdw.alarm.constant;

/**
 * 开放资源的推送状态
 * @author LiuYadai 2023年1月13日14:39:57
 */
public enum OpenSourcePushStatusEnum {

    /**
     * 推送失败
     */
    FAIL(-1),

    /**
     * 推送中
     */
    PENDING(1),

    /**
     * 推送成功
     */
    SUCCESS(2);

    OpenSourcePushStatusEnum(Integer status) {
        this.status = status;
    }

    private Integer status;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
