package com.swd.ljdw.function.pack.entity.pojo.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-轨迹实体
 * @Author ldy
 * @Since 2022/11/15 10:36
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientPosition {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "最后交互时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String dataDt;

    @ApiModelProperty(value = "定位时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String pointDt;

    @ApiModelProperty(value = "定位方式")
    private Integer pointType;

    @ApiModelProperty(value = "开始的经度")
    private Double slon;

    @ApiModelProperty(value = "结束的经度")
    private Double slat;

    @ApiModelProperty(value = "开始的经度")
    private Double slonc;

    @ApiModelProperty(value = "结束的经度")
    private Double slatc;

    @ApiModelProperty(value = "经度")
    private Double lon;

    @ApiModelProperty(value = "纬度")
    private Double lat;

    @ApiModelProperty(value = "经度")
    private Double lonc;

    @ApiModelProperty(value = "纬度")
    private Double latc;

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

    @ApiModelProperty(value = "是否是停车点")
    private Boolean isStop=false;

    @ApiModelProperty(value = "里程")
    private Integer signalMile;

    @ApiModelProperty(value = "累计里程")
    private Integer mileage;

    @ApiModelProperty(value = "扩展字段")
    private String exData;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "是否补传的数据")
    private Boolean attachFlag;

    @ApiModelProperty(value = "开始时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String startTime;

    @ApiModelProperty(value = "结束时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String endTime;

    @ApiModelProperty(value = "定位方式描述")
    private String pointTypeDes;

    @ApiModelProperty(value = "真正的静止时长")
    private Integer realStopTime;
}
