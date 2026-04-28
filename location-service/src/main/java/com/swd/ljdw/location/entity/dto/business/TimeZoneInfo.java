package com.swd.ljdw.location.entity.dto.business;

import lombok.Builder;
import lombok.Data;

import java.time.ZoneId;

@Data
@Builder
public class TimeZoneInfo {
    private String utcTimeStr;
    private Long utcTimeLong;
    private ZoneId zoneId;
}
