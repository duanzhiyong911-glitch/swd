package com.swd.ljdw.api.pojo.general.qimen;

import java.util.List;

public class RemoteImeiTrail {
    /**
     * imei
     */
    private String imei;

    /**
     * 位置轨迹信息
     */
    private List<RemoteTrail> trails;


    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public List<RemoteTrail> getTrails() {
        return trails;
    }

    public void setTrails(List<RemoteTrail> trails) {
        this.trails = trails;
    }
}
