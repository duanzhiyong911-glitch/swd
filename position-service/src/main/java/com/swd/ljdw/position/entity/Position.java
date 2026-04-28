package com.swd.ljdw.position.entity;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Map;

/**
 * 位置
 *
 * @author Leon
 * 2017年8月18日 下午6:58:55
 */
@Data
public class Position implements Serializable {
    @ApiModelProperty(value = "车辆id")
    private Long carId;
    /**
     * imei
     */
    @ApiModelProperty(value = "imei号")
    private String imei;
    /**
     * 最后交互时间
     */
    @ApiModelProperty(value = "最后交互时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String dataDt;
    /**
     * 定位时间
     */
    @ApiModelProperty(value = "定位时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String pointDt;
    /**
     * 定位方式
     */
    @ApiModelProperty(value = "定位方式")
    private Integer pointType;
    /**
     * 开始的经度
     */
    @ApiModelProperty(value = "开始的经度")
    private Double slon;
    /**
     * 结束的经度
     */
    @ApiModelProperty(value = "开始的纬度")
    private Double slat;
    /**
     * 开始的经度
     */
    @ApiModelProperty(value = "开始的校准经度")
    private Double slonc;
    /**
     * 结束的经度
     */
    @ApiModelProperty(value = "开始的校准纬度")
    private Double slatc;
    /**
     * 经度
     */
    @ApiModelProperty(value = "经度")
    private Double lon;
    /**
     * 纬度
     */
    @ApiModelProperty(value = "纬度")
    private Double lat;
    /**
     * 经度
     */
    @ApiModelProperty(value = "校准经度")
    private Double lonc;
    /**
     * 纬度
     */
    @ApiModelProperty(value = "校准纬度")
    private Double latc;
    /**
     * 海拔高度
     */
    @ApiModelProperty(value = "海拔高度")
    private Integer altitude;
    /**
     * 速度
     */
    @ApiModelProperty(value = "速度")
    private Integer speed;
    /**
     * 方向
     */
    @ApiModelProperty(value = "方向")
    private Integer dir;
    /**
     * 状态
     */
    @ApiModelProperty(value = "状态")
    private String status;
    /**
     * 告警
     */
    @ApiModelProperty(value = "告警")
    private String alarm;
    /**
     * 停止时间
     */
    @ApiModelProperty(value = "停止时间")
    private Integer stopTime;
    /**
     * 是否是停车点
     */
    @ApiModelProperty(value = "是否是停车点")
    private Boolean isStop = false;
    /**
     * 里程
     */
    @ApiModelProperty(value = "里程")
    private Integer signalMile;

    private String statFlag;
    /**
     * 累计里程
     */
    @ApiModelProperty(value = "累计里程")
    private Integer mileage;
    /**
     * 扩展字段
     */
    @ApiModelProperty(value = "扩展字段")
    private String exData;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "是否触碰")
    private Boolean attachFlag;

    @ApiModelProperty(value = "开始时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String startTime;

    @ApiModelProperty(value = "结束时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String endTime;
    /**
     * 定位方式描述
     */
    @ApiModelProperty(value = "定位方式描述")
    private String pointTypeDes;

    @ApiModelProperty(value = "真实停留时长")
    private Integer realStopTime;

    @ApiModelProperty(value = "拓展字段map")
    private Map<String, String> exDataMap;

    /**
     * UTC毫秒
     */
    @ApiModelProperty(value = "UTC毫秒")
    private Long longTime;

    public String getPointDt() {
        return DateUtil.format(DateUtil.parse(this.pointDt), "yyyy-MM-dd HH:mm:ss");
    }

    public String getOriginalPointDt() {
        return pointDt;
    }

    @Override
    public String toString() {
        return "Position{" +
                "carId=" + carId +
                ", imei='" + imei + '\'' +
                ", dataDt='" + dataDt + '\'' +
                ", pointDt='" + pointDt + '\'' +
                ", pointType=" + pointType +
                ", slon=" + slon +
                ", slat=" + slat +
                ", slonc=" + slonc +
                ", slatc=" + slatc +
                ", lon=" + lon +
                ", lat=" + lat +
                ", lonc=" + lonc +
                ", latc=" + latc +
                ", altitude=" + altitude +
                ", speed=" + speed +
                ", dir=" + dir +
                ", status='" + status + '\'' +
                ", alarm='" + alarm + '\'' +
                ", stopTime=" + stopTime +
                ", isStop=" + isStop +
                ", signalMile=" + signalMile +
                ", mileage=" + mileage +
                ", exData='" + exData + '\'' +
                ", remark='" + remark + '\'' +
                ", attachFlag=" + attachFlag +
                ", startTime='" + startTime + '\'' +
                ", endTime='" + endTime + '\'' +
                ", pointTypeDes='" + pointTypeDes + '\'' +
                '}';
    }


}
