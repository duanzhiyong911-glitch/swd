package com.swd.ljdw.commons.constant;

/**
 * @author zcone
 */
public class CarFenceConstant {

    /**
     * 私有围栏
     */
    public static final Integer PRIVATE_FENCE = 0;

    /**
     * 公有围栏
     */
    public static final Integer PUBLIC_FENCE = 1;

    /**
     * 平台-立即定位
     */
    public static final Integer PLATFORM_LJDW = 0;

    /**
     * 平台-汽车金融
     */
    public static final Integer PLATFORM_CAR_FINANCE = 1;


    // 围栏形状

    public static Integer Circle = 0;

    public static Integer Polygon = 1;

    public static Integer TeamFence = 1;

    /**
     * 行政区域围栏
     */
    public static Integer District = 2;

    public enum FenceEnum {
        /**
         * 圆形 0
         */
        CIRCLE(0, "圆形"),
        /**
         * "多边形" 1
         */
        POLYGON(1, "多边形"),
        /**
         * 行政围栏 2
         */
        ADMINISTRATIVE(2, "行政围栏");


        private int code;
        private String msg;

        FenceEnum(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }

}
