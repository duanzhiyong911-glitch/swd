package com.swd.ljdw.commons.constant;

/**
 * 偏好
 * <br/>
 * <br/>
 * 其余偏好设置ID及对应取值待定<br/>
 * 参考<a href="http://showdoc.gpsnow.net/web/#/5?page_id=568">自定义偏好</a>
 *
 * @author LSY
 * @since 2024/11/2
 */
public interface Preference {
    /** 聚合偏好 */
    class Cluster implements Preference {
        public static final Long ID = 56L;

        // 关闭聚合
        public static final String CLOSE = "0";
        // 开启聚合
        public static final String OPEN = "1";

        public static final String DEFAULT_VALUE = CLOSE;
    }

    /** 里程偏好 */
    class Mileage implements Preference {
        public static final Long ID = 100L;

        // 公里
        public static final String KM = "0";
        // 英里
        public static final String MI = "1";

        public static final String DEFAULT_VALUE = KM;
    }

    /** 时间格式偏好 */
    class TIME_FORMAT implements Preference {
        public static final Long ID = 102L;

        // 24小时制 24-hour clock
        public static final String THE_24HOUR_CLOCK = "0";
        // 12小时制 12-hour clock
        public static final String THE_12HOUR_CLOCK = "1";

        public static final String DEFAULT_VALUE = THE_24HOUR_CLOCK;
    }
}
