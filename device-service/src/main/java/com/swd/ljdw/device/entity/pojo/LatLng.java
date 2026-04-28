package com.swd.ljdw.device.entity.pojo;


import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.Objects;

/**
 * @author saiuna
 * @Date: 2021/5/27  17:23
 */
@Slf4j
public class LatLng implements Serializable {
    private static final long serialVersionUID = -685262615716555146L;
    /** 纬度 */
    public double latitude;
    /** 经度 */
    public double longitude;

    public Long carId;

    /** 是否在线 */
    private Integer online;
//    public LatLng(double latitude, double longitude) {
//        this(latitude, longitude, true);
//    }


    public Integer getOnline() {
        return online;
    }

    public void setOnline(Integer online) {
        this.online = online;
    }

    public LatLng() {
    }

    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public LatLng(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public LatLng(double latitude, double longitude, boolean isCheck) {
        if (isCheck) {
            double longitudeBottom = -180.0D;
            double longitudeTop = 180.0D;
            double latitudeBottom = -90.0D;
            double latitudeTop = 90.0D;
            if (longitudeBottom <= longitude && longitude < longitudeTop) {
                this.longitude = longitude;
            } else {
                this.longitude = ((longitude - 180.0D) % 360.0D + 360.0D) % 360.0D - 180.0D;
            }

            if (latitude < latitudeBottom || latitude > latitudeTop) {
                log.warn("非法坐标值 lat,lon = {},{}", latitude, longitude);
            }

            this.latitude = Math.max(latitudeBottom, Math.min(latitudeTop, latitude));
        } else {
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    @Override
    public LatLng clone() {
        return new LatLng(this.latitude, this.longitude);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LatLng latLng = (LatLng) o;
        return Double.compare(latLng.latitude, latitude) == 0 &&
                Double.compare(latLng.longitude, longitude) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude);
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("LatLng{");
        sb.append("latitude=").append(latitude);
        sb.append(", longitude=").append(longitude);
        sb.append('}');
        return sb.toString();
    }
}
