package com.swd.ljdw.location.entity.dto.qimen;

import java.util.List;

public class ImeiTrail {
    /**
     * imei
     */
    private String imei;

    /**
     * 位置轨迹信息
     */
    private List<Trail> trails;


    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public List<Trail> getTrails() {
        return trails;
    }

    public void setTrails(List<Trail> trails) {
        this.trails = trails;
    }
}
