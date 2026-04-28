package com.swd.ljdw.function.pack.constant;

public class SystemMessageConstant {

    /**
     * 消息类型：1.订阅支付成功 2.订阅过期提醒
     * */

    public static final int subscribe_pay_success = 1;

    public static final int subscribe_exp_reminder = 2;

    /**
     * 是否已读：1.已读 0.未读
     * */

    public static final int READ = 1;

    public static final int UNREAD = 0;

    /**
     * 逻辑删除：1.已删除 0.未删除
     * */

    public static final int DELETE = 1;

    public static final int UNDELETE = 0;

    /**
     * 系统消息提醒  SUBSCRIPTION_SUCCESSFUL 30100   SUBSCRIPTION_EXPIRE 30101
     * */
    public static String SUBSCRIPTION_SUCCESSFUL = "30100";

    public static String SUBSCRIPTION_EXPIRE = "30101";

}
