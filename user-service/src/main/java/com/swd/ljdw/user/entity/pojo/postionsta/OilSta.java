package com.swd.ljdw.user.entity.pojo.postionsta;

public class OilSta {
    /**
     * 主油箱剩余油量ov
     */
    private Double oil;

    /**
     * 副油箱剩余油量ov1
     */
    private Double oil1;
    /**
     * ACC状态s true : 开 ， false : 关
     */
    private Boolean accStatus;
    /**
     * 速度
     */
    private Integer speed;

    /** 定位时间 */
    private String pointDt;

    public OilSta() {
    }

    public OilSta(Double oil, Integer speed, String pointDt) {
        this.oil = oil;
        this.speed = speed;
        this.pointDt = pointDt;
    }



    public OilSta(Double oil, Double oil1, Integer speed, String pointDt) {
        this.oil = oil;
        this.oil1 = oil1;
        this.speed = speed;
        this.pointDt = pointDt;
    }

    public Double getOil() {
        return oil;
    }

    public void setOil(Double oil) {
        this.oil = oil;
    }

    public Double getOil1() {
        return oil1;
    }

    public void setOil1(Double oil1) {
        this.oil1 = oil1;
    }

    public Boolean getAccStatus() {
        return accStatus;
    }

    public void setAccStatus(Boolean accStatus) {
        this.accStatus = accStatus;
    }

    public Integer getSpeed() {
        return speed;
    }

    public void setSpeed(Integer speed) {
        this.speed = speed;
    }

    public String getPointDt() {
        return pointDt;
    }

    public void setPointDt(String pointDt) {
        this.pointDt = pointDt;
    }
}
