package com.swd.ljdw.device.entity.pojo;


/**
 * @author liuhaomin
 * @date 2020/9/15
 */
public class LatLngBounds {
    /** 西南的经纬度 */
    private LatLng southwest;
    /** 东北的经纬度 */
    private LatLng northeast;

    public LatLngBounds(LatLng northeast, LatLng southwest) {
        this.southwest = southwest;
        this.northeast = northeast;
    }

    public LatLngBounds() {
    }


    public boolean contains(LatLng latLng) {
        if (latLng == null) {
            return false;
        } else if (this.northeast != null && this.southwest != null) {
            return this.checkLatitude(latLng.latitude) && this.chechkLongitude(latLng.longitude);
        } else {
            return false;
        }
    }

    private boolean checkLatitude(double latitude) {
        return this.southwest.latitude <= latitude && latitude <= this.northeast.latitude;
    }
    private boolean chechkLongitude(double longitude) {
        if (this.southwest.longitude <= this.northeast.longitude) {
            return this.southwest.longitude <= longitude && longitude <= this.northeast.longitude;
        } else {
            return this.southwest.longitude <= longitude || longitude <= this.northeast.longitude;
        }
    }
    public LatLng getSouthwest() {
        return southwest;
    }

    public void setSouthwest(LatLng southwest) {
        this.southwest = southwest;
    }

    public LatLng getNortheast() {
        return northeast;
    }

    public void setNortheast(LatLng northeast) {
        this.northeast = northeast;
    }

}
