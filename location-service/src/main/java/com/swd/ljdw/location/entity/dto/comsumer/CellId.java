package com.swd.ljdw.location.entity.dto.comsumer;

import java.util.Date;

public class CellId {

    private String lon;

    private String lat;

    private Date createTime;
    /**
     * 移动用户所属国家代号 Mobile Country Code(MCC)
     */
    private Integer mcc;
    /**
     * 移动网号码 Mobile Network Code(MNC)
     */
    private Integer mnc;
    /**
     * 位置区码 Location Area Code (LAC)
     */
    private Integer lac;
    /**
     * 移动基站 Cell Tower ID(Cell ID)
     */
    private Integer cellId;
    /**
     * 经纬度，数据已加密
     */
    private Long lngLat;
    /**
     * 数据有效性标识
     */
    private Integer flag;


    public Integer getMcc() {
        return mcc;
    }

    public void setMcc(Integer mcc) {
        this.mcc = mcc;
    }

    public Integer getMnc() {
        return mnc;
    }

    public void setMnc(Integer mnc) {
        this.mnc = mnc;
    }

    public Integer getLac() {
        return lac;
    }

    public void setLac(Integer lac) {
        this.lac = lac;
    }

    public Integer getCellId() {
        return cellId;
    }

    public void setCellId(Integer cellId) {
        this.cellId = cellId;
    }

    public Long getLngLat() {
        return lngLat;
    }

    public void setLngLat(Long lngLat) {
        this.lngLat = lngLat;
    }

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public String getLon() {
        return lon;
    }

    public void setLon(String lon) {
        this.lon = lon;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
