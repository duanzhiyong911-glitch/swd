package com.swd.ljdw.user.entity.pojo.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 锁车门指令
 * @Author ZCone
 * @Since 2023/2/18 17:41
 */
@Data
@ApiModel(description = "锁车门DTO")
public class ControlLockDoorDTO {

    @ApiModelProperty(value = "设备imei")
    private String imei;

    @ApiModelProperty(value = "是否锁车门：1.是 0.否")
    private Integer isLockDoor;

    /** 用户id */
    private Long userId;
    /** 用户类型 */
    private Integer userType;
}
