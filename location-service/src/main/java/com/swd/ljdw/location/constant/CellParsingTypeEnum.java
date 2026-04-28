package com.swd.ljdw.location.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CellParsingTypeEnum {
    Baidu("0","【百度】"),
    WayZ("1","【维智】"),
    WayZ_Abroad("2","【维智-海外】"),
    ;
    private final String type;
    private final String desc;

}
