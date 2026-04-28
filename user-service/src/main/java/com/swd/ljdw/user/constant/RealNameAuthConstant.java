package com.swd.ljdw.user.constant;

/**
 * @author ZhangQin
 * @description 实名认证常量
 * @date 2023/10/10
 */
public class RealNameAuthConstant {
    // client_real_name_auth type 类型，0为个人认证，1为企业认证
    /**
     * 个人实名
     */
    public static final Integer PERSONAL_REAL_NAME = 0;
    /**
     * 企业实名
     */
    public static final Integer BUSINESS_REAL_NAME = 1;

    // ========== 认证状态 ================
    /**
     * 0.未认证
     */
    public static final Integer NO_AUTH = 0;
    /**
     * 1：认证中
     */
    public static final Integer AUTHING = 1;
    /**
     * 2：已认证
     */
    public static final Integer ALREADY_AUTH = 2;
    /**
     * 3：认证失败
     */
    public static final Integer AUTH_FAIL = 3;

    // ============== 审核状态 ============
    /**
     * 审核中
     */
    public static final Integer IN_AUDIT = 0;
    /**
     * 审核通过
     */
    public static final Integer AUDIT_SUCCESS = 1;
    /**
     * 审核不通过
     */
    public static final Integer AUDIT_FAIL = 2;

    // ============ 审核结果 ============

    /**
     * 同意
     */
    public static final Integer AUDIT_AGREE = 0;
    /**
     * 不同意
     */
    public static final Integer AUDIT_DISAGREE = 1;

}
