package com.swd.ljdw.location.entity.dto.business;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 加油区间
 * @author saiuna
 * @Date: 2021/3/15  16:18
 */
@Data
public class RefuelSta implements Serializable {
    private static final long serialVersionUID = 3767343802200205627L;
    /**邮箱号 1： 主油箱， 2： 副油箱1号， 以此扩展， 默认 1*/
    @ApiModelProperty(value = "邮箱号 1： 主油箱， 2： 副油箱1号， 以此扩展， 默认 1")
    private Integer oilNum;

    @ApiModelProperty(value = "加油总量")
    private Double volume;

    @ApiModelProperty(value = "起始时间")
    private String startTime;
    
    @ApiModelProperty(value = "结束时间")
    private String endTime;
    
    @ApiModelProperty(value = "初始油量")
    private Double startOil;
    
    @ApiModelProperty(value = "结束油量")
    private Double endOil;

    @ApiModelProperty(value = "原始经度")
    private Double lon;

    @ApiModelProperty(value = "原始纬度")
    private Double lat;

    @ApiModelProperty(value = "校准后的经度")
    private Double lonc;

    @ApiModelProperty(value = "校准后的纬度")
    private Double latc;

    @ApiModelProperty(value = "油量状态 1正常， 0： 异常（偷油）")
    private Integer status;
    
    @ApiModelProperty(value = "油量变化总时长（s）")
    private Long totalRefuelTimes;

    @ApiModelProperty(value = "refuleTime")
    private String refuleTime;

    @ApiModelProperty(value = "refuleTimes 的时间戳")
    private Long refuleTimeStamp;


    public RefuelSta() {
    }

    /***
     * 区间 - 态
     * @param lon
     * @param lat
     */
    public RefuelSta(Double volume, String refuleTime, Double lon, Double lat) {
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
    public RefuelSta(Double volume, String refuleTime, Long refuleTimeStamp, Double lon, Double lat, Double lonc, Double latc) {
        this.volume = volume;
        this.refuleTime = refuleTime;
        this.refuleTimeStamp = refuleTimeStamp;
        this.status = 1;
        this.lon = lon;
        this.lat = lat;
        this.lonc = lonc;
        this.latc = latc;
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
        sb.append(", statues=").append(status);
        sb.append(", refuleTime='").append(refuleTime).append('\'');
        sb.append(", refuleTimeStamp=").append(refuleTimeStamp);
        sb.append('}');
        return sb.toString();
    }
}
