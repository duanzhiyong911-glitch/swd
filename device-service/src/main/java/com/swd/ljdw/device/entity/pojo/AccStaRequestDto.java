package com.swd.ljdw.device.entity.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AccStaRequestDto {

    @ApiModelProperty("目标用户id")
    private Long entId;

    @ApiModelProperty("设备id")
    private Long carId;

    @ApiModelProperty("ACC统计状态(1:打开；0:关闭;无：全部)")
    private Integer state;

    @ApiModelProperty("地图类型")
    private Integer mapType;

    /**数量*/
    private Integer pageSize = 20;

    /**页码*/
    private Integer pageIndex = 1;

    /**开始时间*/
    private String startTime;

    /**结束时间*/
    private String endTime;

    private Integer offset;

}
