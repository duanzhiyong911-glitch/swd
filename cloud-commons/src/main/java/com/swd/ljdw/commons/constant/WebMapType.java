package com.swd.ljdw.commons.constant;

import lombok.Getter;

/**
 * Web端地图类型
 * @author LSY
 * @since 2024/9/27
 */
@Getter
public enum WebMapType {
    /* 百度 */
    BAIDU(1),
    /* 谷歌 */
    GOOGLE(2),
    /* 必应 */
    BING(3);

    private final Integer code;

    WebMapType(Integer code) {
        this.code = code;
    }

    public static WebMapType toWebMapType(Integer code) {
        for (WebMapType webMapType : WebMapType.values()) {
            if (webMapType.getCode().equals(code)) {
                return webMapType;
            }
        }
        return null;
    }
}
