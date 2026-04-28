package com.swd.ljdw.function.pack.constant;

/**
 * @author yanzu
 * @description 活动套餐
 * @create 2023-10-13 10:50
 **/
public class ActivityConstant {

    public static final String WARM_UP_PACKAGE = "活动套餐";

    public static final Long WARM_UP_ACTIVITY_ID = 1L;

    /**
     * 免费体验弹窗
     */
    public static final Integer WARM_UP_FREE_WINDOW = 1;

    /**
     * 体验到期弹窗
     */
    public static final Integer WARM_UP_EXPIRE_WINDOW = 2;

    /**
     * 布局类型
     */
    public static final Integer LAYOUT_TYPE_BUTTON = 1;

    public static final Integer LAYOUT_TYPE_WINDOW = 2;

    /**
     * 参与活动的用户类型
     */
    //老用户
    public static final Integer WARM_UP_OLD_USER = 1;
    //受邀用户
    public static final Integer WARM_UP_INVITED_USER = 2;
    //非目标用户
    public static final Integer WARM_UP_NOT_TARGET = 3;

    // 7天限免按钮id
    public static final Long WARM_UP_BUTTON_7_DAYS_FREE = 1L;

    // 7.5折扣按钮id
    public static final Long WARM_UP_BUTTON_DISCOUNT = 2L;

}
