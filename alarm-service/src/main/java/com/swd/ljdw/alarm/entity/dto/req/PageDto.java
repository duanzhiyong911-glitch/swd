package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 基础请求参数
 */
@Data
@ApiModel("基础请求参数")
public class PageDto {

    @ApiModelProperty(value = "数量", example = "20")
    private Integer pageSize = 20;

    @ApiModelProperty(value = "页码", example = "1")
    private Integer pageIndex = 1;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;
    @ApiModelProperty(value = "偏移量", example = "0")
    private Integer offset;

    public Integer getOffset(){
        return (pageIndex-1)*pageSize;
    }
}
