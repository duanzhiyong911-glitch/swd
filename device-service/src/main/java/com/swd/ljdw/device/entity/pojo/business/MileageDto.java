package com.swd.ljdw.device.entity.pojo.business;

import java.util.List;

public class MileageDto {

    private String imei;

    private List<String> imeis;

    /**百公里油耗*/
    private Double fuelConsumption;

    private String startTime;

    private String endTime;
    /**时区*/
    private Integer timeZoneSecond;

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public Double getFuelConsumption() {
        return fuelConsumption;
    }

    public void setFuelConsumption(Double fuelConsumption) {
        this.fuelConsumption = fuelConsumption;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Integer getTimeZoneSecond() {
        return timeZoneSecond;
    }

    public void setTimeZoneSecond(Integer timeZoneSecond) {
        this.timeZoneSecond = timeZoneSecond;
    }

    public List<String> getImeis() {
        return imeis;
    }

    public void setImeis(List<String> imeis) {
        this.imeis = imeis;
    }

    public MileageDto() {

    }

    public MileageDto(String imei, Double fuelConsumption, String startTime, String endTime, Integer timeZoneSecond) {
        this.imei = imei;
        this.fuelConsumption = fuelConsumption;
        this.startTime = startTime;
        this.endTime = endTime;
        this.timeZoneSecond = timeZoneSecond;
    }
    public MileageDto(List<String> imeis, String startTime, String endTime, Integer timeZoneSecond) {
        this.imeis = imeis;
        this.startTime = startTime;
        this.endTime = endTime;
        this.timeZoneSecond = timeZoneSecond;
    }
}
