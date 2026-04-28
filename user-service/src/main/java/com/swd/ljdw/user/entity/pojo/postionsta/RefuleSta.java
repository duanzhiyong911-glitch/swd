package com.swd.ljdw.user.entity.pojo.postionsta;

import java.io.Serializable;

/**
 * 加油区间
 * @author saiuna
 * @Date: 2021/3/15  16:18
 */
public class RefuleSta implements Serializable {
    private static final long serialVersionUID = 3767343802200205627L;
    /**邮箱号 1： 主油箱， 2： 副油箱1号， 以此扩展， 默认 1*/
    private Integer oilNum;

    /**加油总量*/
    private Double volume;
    /**起始时间*/
    private String startTime;
    /**结束时间*/
    private String endTime;

    /** 原始经度 */
    private Double lon;
    /** 原始纬度 */
    private Double lat;
    /** 校准后的经度 */
    private Double lonc;
    /**  校准后的纬度 */
    private Double latc;

    /**油量状态 1正常， 0： 异常（偷油）*/
    private Integer statues;


    private String refuleTime;

    /**refuleTimes 的时间戳*/
    private Long refuleTimeStamp;


    public RefuleSta() {
    }

    /***
     * 区间 - 态
     * @param lon
     * @param lat
     */
    public RefuleSta(Double volume, String refuleTime, Double lon, Double lat) {
        this.volume = volume;
        this.refuleTime = refuleTime;
        this.lon = lon;
        this.lat = lat;
    }

    /***
     * 区间 - 态
     * @param lon
     * @param lat
     */
    public RefuleSta(Double volume, String refuleTime, Long refuleTimeStamp, Double lon, Double lat, Double lonc, Double latc) {
        this.volume = volume;
        this.refuleTime = refuleTime;
        this.refuleTimeStamp = refuleTimeStamp;
        this.statues = 1;
        this.lon = lon;
        this.lat = lat;
        this.lonc = lonc;
        this.latc = latc;
    }

    public Integer getOilNum() {
        return oilNum;
    }

    public void setOilNum(Integer oilNum) {
        this.oilNum = oilNum;
    }

    public Double getVolume() {
        return volume;
    }

    public void setVolume(Double volume) {
        this.volume = volume;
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

    public Double getLonc() {
        return lonc;
    }

    public void setLonc(Double lonc) {
        this.lonc = lonc;
    }

    public Double getLatc() {
        return latc;
    }

    public void setLatc(Double latc) {
        this.latc = latc;
    }

    public String getRefuleTime() {
        return refuleTime;
    }

    public void setRefuleTime(String refuleTime) {
        this.refuleTime = refuleTime;
    }

    public Long getRefuleTimeStamp() {
        return refuleTimeStamp;
    }

    public void setRefuleTimeStamp(Long refuleTimeStamp) {
        this.refuleTimeStamp = refuleTimeStamp;
    }

    public Integer getStatues() {
        return statues;
    }

    public void setStatues(Integer statues) {
        this.statues = statues;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("RefuleSta{");
        sb.append("oilNum=").append(oilNum);
        sb.append(", volume=").append(volume);
        sb.append(", startTime='").append(startTime).append('\'');
        sb.append(", endTime='").append(endTime).append('\'');
        sb.append(", lon=").append(lon);
        sb.append(", lat=").append(lat);
        sb.append(", lonc=").append(lonc);
        sb.append(", latc=").append(latc);
        sb.append(", statues=").append(statues);
        sb.append(", refuleTime='").append(refuleTime).append('\'');
        sb.append(", refuleTimeStamp=").append(refuleTimeStamp);
        sb.append('}');
        return sb.toString();
    }
}
