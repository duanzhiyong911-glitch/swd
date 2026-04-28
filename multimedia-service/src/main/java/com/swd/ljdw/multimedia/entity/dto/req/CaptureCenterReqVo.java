package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ljy
 */
@Data
public class CaptureCenterReqVo extends CommonBaseReqDto {
    /**
     * 目标用户id
     */
    @ApiModelProperty(value = "组织Id")
    private Long entId;
    /**
     * 车辆ID
     */
    @ApiModelProperty(value = "车辆ID")
    private Long carId;
    /**
     * 设备Id
     */
//    @ApiModelProperty(value = "设备Id")
//    private String machineId;
    /**
     * 是否包含下级
     */
    @ApiModelProperty(value = "是否包含下级", required = true)
    private Boolean subFlag;

    @ApiModelProperty(value = "地图类型，默认百度地图；0:原始类型；1：百度地图；2：谷歌地图；3：高德地图等")
    private Integer mapType = 1;
}
