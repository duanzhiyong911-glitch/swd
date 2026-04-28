package com.swd.ljdw.general.constant.taobao;

/**
 * @Description 淘宝api事件类型
 * @Author ZCone
 * @Since 2022/5/25 16:35
 */
public class TaobaoEventTypeConstant {

    /**
     * 日常上报（未报警）
     */
    public static final String NONE = "NORMAL";

    /**
     * 发货方电子围栏（出电子围栏）
     */
    public static final String OUT_FENCE = "SHIPPED";

    /**
     * 收货方电子围栏（入电子围栏）
     */
    public static final String IN_FENCE = "ARRIVED";
}
