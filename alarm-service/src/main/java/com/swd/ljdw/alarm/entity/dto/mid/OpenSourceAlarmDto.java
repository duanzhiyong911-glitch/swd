package com.swd.ljdw.alarm.entity.dto.mid;

import java.io.Serializable;

/**
 * 推送客户平台的告警消息VO
 * @author LiuYadai
 */
public class OpenSourceAlarmDto implements Serializable {

    /** 告警id */
    private String alarmId;

    /** 设备imei */
    private String imei;

    /** 告警类型 */
    private Integer alarmType;

    /** 告警时间 */
    private String alarmTime;

    /** 定位时间 */
    private String pointTime;

    /** 经度 */
    private Double lon;

    /** 纬度 */
    private Double lat;

    /** 地址 */
    private String address;

    /** 速度 */
    private Integer speed;

    /** 方向 */
    private Integer dir;

    public OpenSourceAlarmDto() {
    }

    public OpenSourceAlarmDto(String alarmId, String imei, Integer alarmType, String alarmTime, String pointTime, Double lon, Double lat, String address, Integer speed, Integer dir) {
        this.alarmId = alarmId;
        this.imei = imei;
        this.alarmType = alarmType;
        this.alarmTime = alarmTime;
        this.pointTime = pointTime;
        this.lon = lon;
        this.lat = lat;
        this.address = address;
        this.speed = speed;
        this.dir = dir;
    }

    public String getAlarmId() {
        return alarmId;
    }

    public void setAlarmId(String alarmId) {
        this.alarmId = alarmId;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public Integer getAlarmType() {
        return alarmType;
    }

    public void setAlarmType(Integer alarmType) {
        this.alarmType = alarmType;
    }

    public String getAlarmTime() {
        return alarmTime;
    }

    public void setAlarmTime(String alarmTime) {
        this.alarmTime = alarmTime;
    }

    public String getPointTime() {
        return pointTime;
    }

    public void setPointTime(String pointTime) {
        this.pointTime = pointTime;
    }

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getSpeed() {
        return speed;
    }

    public void setSpeed(Integer speed) {
        this.speed = speed;
    }

    public Integer getDir() {
        return dir;
    }

    public void setDir(Integer dir) {
        this.dir = dir;
    }

    @Override
    public String toString() {
        return "OpenSourceAlarmVo{" +
                "alarmId='" + alarmId + '\'' +
                ", imei='" + imei + '\'' +
                ", alarmType=" + alarmType +
                ", alarmTime='" + alarmTime + '\'' +
                ", pointTime='" + pointTime + '\'' +
                ", lon=" + lon +
                ", lat=" + lat +
                ", address='" + address + '\'' +
                ", speed=" + speed +
                ", dir=" + dir +
                '}';
    }
}
