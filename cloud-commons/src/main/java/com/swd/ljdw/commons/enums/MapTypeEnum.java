package com.swd.ljdw.commons.enums;

import lombok.Getter;


/**
 * 百度 M1 ,谷歌 M2, PickPonit M3, OSM M4,腾讯 M5, MAPBOX M6,第三方缓存 M7
 */
@Getter
public enum MapTypeEnum {

    baidu("M1", "百度", 3),
    google("M2", "谷歌", 2),
    PickPoint("M3", "PickPoint", 5),
    OSM("M4", "OSM", 4),
    TengXun("M5", "腾讯", 1),
    MAPBOX("M6", "MAPBOX", -1),
    Third("M7", "第三方缓存", -1);

    private final String value;
    private final String name;
    private final Integer addressParsePlatform; //1：腾讯；2：谷歌；3：百度；4：其他；5：PickPoint；8：谷歌街景

    MapTypeEnum(String value, String name, Integer addressParsePlatform) {
        this.value = value;
        this.name = name;
        this.addressParsePlatform = addressParsePlatform;
    }

    public static String getValueByAddressParsePlatform(Integer addressParsePlatform) {
        for (MapTypeEnum mapTypeEnum : MapTypeEnum.values()) {
            if (mapTypeEnum.getAddressParsePlatform().equals(addressParsePlatform)) {
                return mapTypeEnum.getValue();
            }
        }
        return null;
    }
}
