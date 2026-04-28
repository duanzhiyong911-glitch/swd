package com.swd.ljdw.location.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

/**
 * @author lrk
 * @date 2025/10/28
 */
@Getter
@AllArgsConstructor
public enum JcwlImeiMapping {

    // mapping imei start 869340078900000
    A("863018270662727", 1, 235),
    B("868773051842592", 236, 470),
    C("863018270668403", 471, 705),
    D("863018270668377", 706, 940),
    E("868773051866294", 941, 1175),
    F("868773051866310", 1176, 1410),
    G("863010000035167", 1411, 1645),
    H("863010000034996", 1646, 1880),
    I("863010000036249", 1881, 2118),
    ;

    private String imei;
    private int startOffset;
    private int endOffset;

    public static JcwlImeiMapping getByTrueImei(String imei) {
        return Arrays.stream(JcwlImeiMapping.values())
                .filter(v -> StringUtils.equals(v.getImei(), imei))
                .findFirst()
                .orElse(null);
    }

}
