package com.swd.ljdw.api.pojo.device;

/**
 * @author zcone
 */
public class RemoteAccHistoryVo {
    /** imei */
    private String imei;
    /** 定位时间 */
    private String pointDt;
    /** ACC状态 */
    private Integer state;
    /** 停留时间 */
    private Integer time;
    /** 经度 */
    private Double lon;
    /** 纬度 */
    private Double lat;
    /**校验的经度*/
    private Double lonc;
    /**校验的纬度*/
    private Double latc;
    /** 备注 */
    private String remark;

    /**ACC 指定状态的开始时间*/
    private String startTime;
    /**ACC 指定状态的结束时间*/
    private String endTime;

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public String getPointDt() {
        return pointDt;
    }

    public void setPointDt(String pointDt) {
        this.pointDt = pointDt;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }

    public Integer getTime() {
        return time;
    }

    public void setTime(Integer time) {
        this.time = time;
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

    public String getRemark() {
        return remark;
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

    public void setRemark(String remark) {
        this.remark = remark;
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

    @Override
    public String toString() {
        return "AccHistory [imei=" + imei + ", pointDt=" + pointDt + ", state=" + state + ", time=" + time + ", lon="
                + lon + ", lat=" + lat + ", lonc=" + lonc + ", latc=" + latc + ", remark=" + remark + "]";
    }
}
