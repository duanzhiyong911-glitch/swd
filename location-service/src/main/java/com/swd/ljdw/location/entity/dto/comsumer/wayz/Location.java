package com.swd.ljdw.location.entity.dto.comsumer.wayz;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class Location {
    /**
     * 设备扫描到的周围的基站信息
     */
    private List<Cellular> cellulars;


    /**
     * wifis
     */
    private List<WayZWifi> wifis;
}
