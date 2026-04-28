package com.swd.ljdw.api.pojo.location.mileage;

import com.swd.ljdw.api.pojo.location.enums.TrackSegmentStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author xJh
 * @date 2025/12/10
 * 行程片段数据
 **/
@Data
@Accessors(chain = true)
@ApiModel("行程统计返回参数V2")
public class DistanceStaResV2Dto {

    /** 车辆id */
    private Long carId;

    /** 设备名称 */
    @ApiModelProperty("设备名称/车辆名称")
    private String machineName;

    /** 状态描述 (停留/行驶) */
    @ApiModelProperty("状态描述 (停留/行驶)")
    private TrackSegmentStatus status;

    /** 是否停留状态 */
    @ApiModelProperty("是否停留状态 (true: 停留)")
    private Boolean isStop;

    /** 开始时间 */
    @ApiModelProperty("开始时间 (yyyy-MM-dd HH:mm:ss)")
    private String startTime;

    /** 结束时间 */
    @ApiModelProperty("结束时间 (yyyy-MM-dd HH:mm:ss)")
    private String endTime;

    /** 里程 (米) */
    @ApiModelProperty("里程 (米)")
    private Integer mileage;

    /** 时长描述 (xx时xx分xx秒) */
    @ApiModelProperty("时长描述 (xx时xx分xx秒)")
    private String duration;

    /** 时长 (秒) */
    @ApiModelProperty("总时长 (秒)")
    private Long durationSeconds;

    /** 平均速度 (km/h) */
    @ApiModelProperty("平均速度 (km/h)")
    private Double averageSpeed;

    /** 平均速度 (m/h) */
    @ApiModelProperty("平均速度 (m/h)")
    private Double averageSpeedPc;

    /** 最大速度 (km/h) */
    @ApiModelProperty("最大速度 (km/h)")
    private Double maxSpeed;

    /** 最大速度 (m/h) */
    @ApiModelProperty("最大速度 (m/h)")
    private Double maxSpeedPc;

    /** 开始位置字符串 (lon,lat) */
    @ApiModelProperty("开始位置字符串 (lon,lat)")
    private String startLocation;

    /** 结束位置字符串 (lon,lat) */
    @ApiModelProperty("结束位置字符串 (lon,lat)")
    private String endLocation;

    @ApiModelProperty("开始位置经度 (未校正)")
    private Double startLon;

    @ApiModelProperty("开始位置纬度 (未校正)")
    private Double startLat;

    @ApiModelProperty("结束位置经度 (未校正)")
    private Double endLon;

    @ApiModelProperty("结束位置纬度 (未校正)")
    private Double endLat;

    /** 矫正后坐标 */
    @ApiModelProperty("开始位置经度 (矫正后)")
    private Double startLonC;

    @ApiModelProperty("开始位置纬度 (矫正后)")
    private Double startLatC;

    @ApiModelProperty("结束位置经度 (矫正后)")
    private Double endLonC;

    @ApiModelProperty("结束位置纬度 (矫正后)")
    private Double endLatC;
}
