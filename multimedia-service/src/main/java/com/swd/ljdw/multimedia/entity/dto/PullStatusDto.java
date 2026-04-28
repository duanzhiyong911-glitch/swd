package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel("回调状态返回值")
@Data
public class PullStatusDto {


    @ApiModelProperty("状态0 推流到了， 1 超时， 2 异常断流，3，无人观看（未在规定时间观看）4设备主动断连，100正在处理中")
    private String status;


}
