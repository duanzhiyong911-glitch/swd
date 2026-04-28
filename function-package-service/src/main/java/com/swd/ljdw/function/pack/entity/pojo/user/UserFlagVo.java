package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UserFlagVo {
    @ApiModelProperty(value = "是否是新用户 0：否 1：是（v1.7）")
    private Integer newUserFlag;
}
