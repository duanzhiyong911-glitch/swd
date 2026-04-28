package com.swd.ljdw.user.constant;

/**
 * @author ZhangQin
 * @description: 服务商管理-实名认证状态
 * @date 2023/10/31
 */
public enum RealNameStatusEnum {
    /** 未进行企业、个人实名 */
    NO(0, "否"),
    /** 仅进行了企业实名 */
    ENTERPRISEAUTH(1, "企业实名"),
    /** 仅个人实名通过 */
    PERSONALAUTH(2, "个人实名"),
    /** 企业实名认证完成、个人实名认证通过的。 */
    ENTERPRISEANDPERSONALAUTH(3, "企业实名、个人实名"),
    ;
    // 状态
    private int status;
    // 描述
    private String desc;

    RealNameStatusEnum(int status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
