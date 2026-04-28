package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/4/30
 */
@Data
@ApiModel("过期概览实体")
public class ExpireOverViewResDto {
    @ApiModelProperty("已过期数量")
    private Integer expireCount;
    @ApiModelProperty("即将过期数量")
    private Integer expiringCount;
    @ApiModelProperty(value = "已读状态，1表示已读，0表示未读")
    private Integer read;
    @ApiModelProperty(value = "更新时间")
    private String time;
    @ApiModelProperty(value = "创建时间")
    private String createTime;
}
