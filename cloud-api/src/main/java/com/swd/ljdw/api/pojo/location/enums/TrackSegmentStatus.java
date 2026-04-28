package com.swd.ljdw.api.pojo.location.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author xJh
 * @date 2025/12/10
 **/
@Getter
@AllArgsConstructor
public enum TrackSegmentStatus   {
    STOP(0, "停留", true),
    DRIVE(1, "行驶", false);

    @JsonValue
    private final int code;
    private final String desc;
    private final boolean isStop;


    public static TrackSegmentStatus of(Boolean isStop) {
        return Boolean.TRUE.equals(isStop) ? STOP : DRIVE;
    }


    @JsonCreator
    public static TrackSegmentStatus of(Integer code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(v -> v.code == code)
                .findFirst()
                .orElse(null);
    }
}
