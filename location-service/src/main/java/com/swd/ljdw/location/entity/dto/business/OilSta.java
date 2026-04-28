package com.swd.ljdw.location.entity.dto.business;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OilSta {

    @ApiModelProperty(value = "主油箱剩余油量ov")
    private Double oil;

    @ApiModelProperty(value = "副油箱剩余油量ov1")
    private Double oil1;

    @ApiModelProperty(value = "ACC状态s true : 开 ， false : 关")
    private Boolean accStatus;
    
    @ApiModelProperty(value = "速度")
    private Integer speed;

    @ApiModelProperty(value = "定位时间")
    private String pointDt;
    
    /**
     * 加油速率（L/min）=(当前点位油量-上一个点位油量)/(当前点位时间-上一个点位时间)
     */
    @ApiModelProperty(value = "加油速率（L/min）")
    private Double oilRate;
 
    @ApiModelProperty(value = "纬度")
    private Double lat;

    @ApiModelProperty(value = "经度")
    private Double lon;

    @ApiModelProperty(value = "纬度（校正后）")
    private Double latc;

    @ApiModelProperty(value = "经度（校正后）")
    private Double lonc;
    
    /**
     * 油箱校准状态
     */
    private Integer oilCalibration;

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
}
