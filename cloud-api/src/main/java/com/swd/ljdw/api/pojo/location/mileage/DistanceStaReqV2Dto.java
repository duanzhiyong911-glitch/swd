package com.swd.ljdw.api.pojo.location.mileage;

import com.swd.ljdw.api.pojo.location.enums.TrackSegmentStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author xJh
 * @since 2025/12/10
 * @description 行程统计V2接口请求参数
 **/
@Data
@Accessors(chain = true)
@ApiModel("行程统计请求参数V2")
public class DistanceStaReqV2Dto {

    @ApiModelProperty("车辆id")
    private Long carId;

    @ApiModelProperty("地图类型")
    private Integer mapType;

    @ApiModelProperty("间隔时间：秒数")
    private Long intervalTime;

    @ApiModelProperty("里程")
    private Integer mileage;

    @ApiModelProperty("时长：分钟数")
    private Integer driveTime;

    @ApiModelProperty("语言")
    private String lang;

    @ApiModelProperty("状态 0：停留，1：行驶; 不传表示全部")
    private TrackSegmentStatus status;

    @ApiModelProperty(value = "是否过滤轨迹漂移", example = "true", required = false)
    private Boolean filter;

    @ApiModelProperty(value = "定位类型：0：卫星定位，1：卫星定位+LBS，2：卫星定位+LBS+WIFI 3：卫星定位+WIFI", example = "0", required = false)
    private Integer pointType;

    @ApiModelProperty("页数，默认20")
    private Integer pageSize = 20;

    @ApiModelProperty("页码，默认1")
    private Integer pageIndex = 1;

    @ApiModelProperty("开始时间, 例如：2023-02-22 09:18:05")
    private String startTime;

    @ApiModelProperty("结束时间, 例如：2023-02-22 09:18:05")
    private String endTime;

}
