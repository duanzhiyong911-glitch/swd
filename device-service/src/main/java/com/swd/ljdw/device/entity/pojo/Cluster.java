package com.swd.ljdw.device.entity.pojo;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;

public class Cluster implements Serializable {

    private static final long serialVersionUID = -5395248007484149223L;
    /** 该聚合点中心位置 */
    private LatLng mLatLng;

    private int count;

    /** 在线数量 */
    private int onlineCount;

    /** 离线数量 */
    private int offlineCount;


    public int getOnlineCount() {
        return onlineCount;
    }

    public void setOnlineCount(int onlineCount) {
        this.onlineCount = onlineCount;
    }

    public int getOfflineCount() {
        return offlineCount;
    }

    public void setOfflineCount(int offlineCount) {
        this.offlineCount = offlineCount;
    }

    /** 该聚合点方格范围 */
    @JsonIgnore
    private LatLngBounds latLngBounds;

    public Cluster() {
    }

    public Cluster(LatLng latLng) {
        mLatLng = latLng;
        latLngBounds=new LatLngBounds();
        count=0;
    }
    public void addCount() {
        count++;
    }
    public void addonlineCount() {
        onlineCount++;
    }
    public void addofflineCount() {
        offlineCount++;
    }

    public LatLngBounds getLatLngBounds() {
        return latLngBounds;
    }

    public void setLatLngBounds(LatLngBounds latLngBounds) {
        this.latLngBounds = latLngBounds;
    }

    public LatLng getCenterLatLng() {
        return mLatLng;
    }

    public int getCount() {
        return count;
    }
}
