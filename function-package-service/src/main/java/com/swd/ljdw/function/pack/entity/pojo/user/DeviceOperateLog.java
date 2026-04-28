package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class DeviceOperateLog {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("设备类型名称")
    private String machineTypeName;
    @ApiModelProperty("设备名称")
    private String name;
    @ApiModelProperty("操作用户")
    private String operatingUser;
    @ApiModelProperty("操作类型（0：绑定 1：解绑）")
    private Integer operationType;
    @ApiModelProperty("创建时间")
    private Date createTime;
    @ApiModelProperty("更新时间")
    private Date updateTime;
}
