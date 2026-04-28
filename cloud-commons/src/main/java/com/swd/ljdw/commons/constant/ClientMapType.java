package com.swd.ljdw.commons.constant;

import lombok.Getter;

import java.util.Objects;

/**
 * 移动端地图类型
 * @author LSY
 * @since 2024/9/27
 */
@Getter
public enum ClientMapType {
    /* 百度 */
    BAIDU(1),
    /* 谷歌 */
    GOOGLE(2),
    /* 必应 */
    BING(3),
    /* 高德/苹果 */
    GAODE_OR_APPLE(6);

    private final Integer code;

    ClientMapType(Integer code) {
        this.code = code;
    }

    public static ClientMapType toClientMapType(Integer code) {
        for (ClientMapType clientMapType : ClientMapType.values()) {
            if (clientMapType.getCode().equals(code)) {
                return clientMapType;
            }
        }
        return null;
    }

    public static WebMapType toWebMapType(Integer code) {
        ClientMapType clientMapType = toClientMapType(code);
        if (Objects.isNull(clientMapType)) {
            return null;
        }
        switch (clientMapType) {
            case GOOGLE:
                return WebMapType.GOOGLE;
            case BING:
                return WebMapType.BING;
            case BAIDU:
            case GAODE_OR_APPLE:
            default:
                return WebMapType.BAIDU;
        }
    }
}
