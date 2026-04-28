package com.swd.ljdw.device.entity.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AccTotalTimeRequestDto {


    @ApiModelProperty("设备id")
    private Long carId;

    @ApiModelProperty("ACC统计状态(1:打开；0:关闭;无：全部)")
    private Integer state;

    @ApiModelProperty("地图类型")
    private Integer mapType;

    /**开始时间*/
    private String startTime;

    /**结束时间*/
    private String endTime;

    private Long entId;


}
