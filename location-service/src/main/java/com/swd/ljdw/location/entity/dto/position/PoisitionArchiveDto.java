package com.swd.ljdw.location.entity.dto.position;

import java.util.Map;

public class PoisitionArchiveDto {
    private Map<String, Object> params;

    private String imei;

    private Long carId;

    private String yesterday;

    public PoisitionArchiveDto() {
    }

    public PoisitionArchiveDto(Map<String, Object> params, String imei, Long carId, String yesterday) {
        this.params = params;
        this.imei = imei;
        this.carId = carId;
        this.yesterday = yesterday;
    }

    public Map<String, Object> getParams() {
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public String getYesterday() {
        return yesterday;
    }

    public void setYesterday(String yesterday) {
        this.yesterday = yesterday;
    }
}
