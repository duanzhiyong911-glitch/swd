package com.swd.ljdw.location.entity.dto.business;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;


/**
 * 数据对象
 *
 * @author : icxx
 * @since 2023-08-14
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="DrivingAnalysisArchiveDTO", description="")
public class DrivingAnalysisArchiveDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 雪花id
     */
    @ApiModelProperty(value = "雪花id")
    private Long id;

    /**
     * 设备名称
     */
    @ApiModelProperty(value = "设备名称")
    private String machineName;


    /**
     * imei号
     */
    @ApiModelProperty(value = "imei号")
    private String imei;

    /**
     * 行驶时间
     */
    @ApiModelProperty(value = "行驶时间")
    private String drivingTime;

    /**
     * 里程
     */
    @ApiModelProperty(value = "里程")
    private Integer mileage;

    /**
     * 加速次数
     */
    @ApiModelProperty(value = "加速次数")
    private Integer accelerationCount;

    /**
     * 减速次数
     */
    @ApiModelProperty(value = "减速次数")
    private Integer slowdownCount;

    /**
     * 急转弯次数
     */
    @ApiModelProperty(value = "急转弯次数")
    private Integer sharpturnCount;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    /**
     * 开始经度
     */
    @ApiModelProperty(value = "开始经度")
    private Double startLon;

    /**
     * 开始纬度
     */
    @ApiModelProperty(value = "开始纬度")
    private Double startLat;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    /**
     * 结束经度
     */
    @ApiModelProperty(value = "结束经度")
    private Double endLon;

    /**
     * 结束纬度
     */
    @ApiModelProperty(value = "结束纬度")
    private Double endLat;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;




}
