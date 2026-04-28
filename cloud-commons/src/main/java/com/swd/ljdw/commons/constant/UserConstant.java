package com.swd.ljdw.commons.constant;

/**
 * @author zcone
 */
public class UserConstant {
    /** saas新增*/

    /**
     * saas(经销商/服务商/政企/斯沃德管理员)
     */
    public static final int USER_TYPE_SAAS = 1;
    /**
     * 单设备
     */
    public static final int USER_TYPE_CAR = 2;
    /**
     * c端用户
     */
    public static final int USER_TYPE_CLIENT = 3;
    /**
     * 邮箱注册用户
     */
    public static final int USER_TYPE_EMAIL = 10;
//    public static final int USER_CLIENT_PC = 1;
//    public static final int USER_CLIENT_APP = 2;
    public static final int USER_BUZ_TOB = 1;
    public static final int USER_BUZ_TOC = 2;

    /**
     * 管理员
     */
    public static final Integer ACCOUNT_ADMIN = 0;
    /**
     * 经销商
     */
    public static final Integer ACCOUNT_AGENT = 1;
    /**
     * 用户
     */
    public static final Integer ACCOUNT_USER = 2;
    /**
     * 物流用户
     */
    public static final Integer ACCOUNT_LOGISTICS = 3;
    /**
     * 租赁用户
     */
    public static final Integer ACCOUNT_LEASE = 4;
    /**
     * 车辆用户
     */
    public static final Integer ACCOUNT_CAR = 5;
    /**
     * 风控用户
     */
    public static final Integer ACCOUNT_FK = 6;
    /**
     * 汽车金融用户
     */
    public static final Integer ACCOUNT_CAR_FINANCE = 7;
    /**
     * C端服务商
     */
    public static final Integer ACCOUNT_CLIENT = 8;
    /**
     * C端手机用户,该用户类型存放在C端client_user表
     */
    public static final Integer ACCOUNT_CLIENT_USER = 9;
    /**
     * 定制用户，该用户类型存放在customize_user表
     */
    public static final Integer ACCOUNT_CUSTOMIZED_USER = 10;
    /**
     * 虚拟用户
     */
    public static final Integer ACCOUNT_VIRTUAL = 999;
    /**
     * 管理员的 角色userType
     */
    public static final Integer ROLE_ADMIN_TYPE = 0;
    /**
     * 实体用户的 角色userType
     */
    public static final Integer ROLE_NORMAL_TYPE = 1;
    /**
     * 虚拟用户的 角色userType
     */
    public static final Integer ROLE_VIRTUAL_TYPE = 999;
    /**
     * 管理用名称
     */
    public static final String ADMIN_NAME = "swd";
    /**
     * 超级管理编号
     */
    public static final Long SUPER_ADMIN_NUM = 1L;
    /**
     * 管理员父级编号
     */
    public static final Long ADMIN_PARENT_ID = -1L;
    
    /**最大批处理数*/
    public static final int MAX_COUNT = 1000;

    public static String EMAIL_SPLIT = ";";


}
