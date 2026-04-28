package com.swd.ljdw.commons.pojo;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Map;

/**
 * 蓝牙包位置
 *
 * @author lrk
 */
@Data
public class BluetoothPosition implements Serializable {

    @ApiModelProperty(value = "imei号")
    private String imei;


    @ApiModelProperty(value = "定位时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String pointDt;

    @ApiModelProperty(value = "经度")
    private Double lon;

    @ApiModelProperty(value = "纬度")
    private Double lat;

    @ApiModelProperty(value = "海拔高度")
    private Integer altitude;

    @ApiModelProperty(value = "速度")
    private Integer speed;

    @ApiModelProperty(value = "方向")
    private Integer dir;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "告警")
    private String alarm;

    @ApiModelProperty(value = "停止时间")
    private Integer stopTime;


    @ApiModelProperty(value = "里程")
    private Integer signalMile;

    private String statFlag;


    @ApiModelProperty(value = "扩展字段")
    private String exData;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "拓展字段map")
    private Map<String, String> exDataMap;

    @ApiModelProperty(value = "UTC毫秒")
    private Long longTime;

    @ApiModelProperty(value = "蓝牙模块MAC地址")
    private String mac;

    @ApiModelProperty(value = "定位方式")
    private Integer pointType;

    /**
     * 油箱类型
     */
    private Integer fuelTankType;
    /**
     * 副油箱开关状态
     */
    private Integer auxSwitch;

    public String getPointDt() {
        return DateUtil.format(DateUtil.parse(this.pointDt), "yyyy-MM-dd HH:mm:ss");
    }

    @Override
    public String toString() {
        return "BluetoothPosition{" +
                "imei='" + imei + '\'' +
                ", pointDt='" + pointDt + '\'' +
                ", lon=" + lon +
                ", lat=" + lat +
                ", altitude=" + altitude +
                ", speed=" + speed +
                ", dir=" + dir +
                ", status='" + status + '\'' +
                ", alarm='" + alarm + '\'' +
                ", stopTime=" + stopTime +
                ", signalMile=" + signalMile +
                ", statFlag='" + statFlag + '\'' +
                ", exData='" + exData + '\'' +
                ", remark='" + remark + '\'' +
                ", exDataMap=" + exDataMap +
                ", longTime=" + longTime +
                ", mac='" + mac + '\'' +
                '}';
    }
}
