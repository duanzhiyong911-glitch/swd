package com.swd.ljdw.location.feign.dto;

public class CarImeiDto {
    /** 车辆id */
    private Long carId;
    /** imei */
    private String imei;

    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("CarImeiDto{");
        sb.append("carId=").append(carId);
        sb.append(", imei='").append(imei).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
