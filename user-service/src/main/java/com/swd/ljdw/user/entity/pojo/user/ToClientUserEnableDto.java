package com.swd.ljdw.user.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ToClientUserEnableDto {
    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("是否可用：1.是 0.否")
    private Integer available;
}
