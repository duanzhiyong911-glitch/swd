package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ValidBoundCarVO {
    @ApiModelProperty(value = "登录账号是否绑定设备：1.是 0.否")
    private Integer boundFlag;
}
