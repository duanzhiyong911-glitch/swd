package com.swd.ljdw.user.constant;

/**
 * 角色类型用到的常量值
 *
 * @author huangjd
 * @date 2024/6/24 10:45
 */
public interface RoleTypeConstant {

    /**
     * 单设备登录的用户本来是没有角色的概念，这里为了与角色菜单逻辑统一，增加一个角色.
     * 判断单设备用户的逻辑：
     *  1、根据登录用户类型（userType）来做判断：1.saas(经销商/服务商/政企/斯沃德管理员) 2.单设备 3.c端用户
     *
     *  单设备用户的role_perm = "toB_single_device_login_users"
     */
    String TOB_SINGLE_DEVICE_LOGIN_USERS = "toB_single_device_login_users";

    /**
     * B端-swd-超级管理员
     */
    String TOB_SWD_SUPER_ADMIN = "tob_swd_super_admin";

    /**
     * B端-经销商-管理员
     */
    String TOB_AGENT_SUPER_ADMIN = "tob_agent_super_admin";

    /**
     * B端-政企-管理员
     */
    String TOB_GOVT_SUPER_ADMIN = "tob_govt_super_admin";

    /**
     * B端-普通用户-管理员
     */
    String TOB_COMMON_USER_SUPER_ADMIN = "tob_common_user_super_admin";

    /**
     * B端-体验账号
     */
    String TOB_EXPERIENCE_ACCOUNT = "tob_experience_account";


}
