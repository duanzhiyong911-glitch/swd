package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class CarGroupReq {

    @ApiModelProperty(value = "目标用户编号")
    private Long targetUserId;
    @ApiModelProperty(value = "当前用户编号")
    private Long userId;
    @ApiModelProperty(value = "指定分组")
    private Long carGroupId;
    @ApiModelProperty(value = "设备类型")
    private Integer machineTypeId;
    @ApiModelProperty(value = "多个设备类型id，用逗号隔开")
    private String machineTypeIds;
    @ApiModelProperty(value = "设备名称")
    private Integer machineName;
    @ApiModelProperty(value = "前缀匹配imei号")
    private String imei;
    @ApiModelProperty(value = "所有分组标志")
    private Boolean allGroupFlag;
    @ApiModelProperty(value = "对象id")
    private Long objectId;
    @ApiModelProperty(value = "对象类型 1.组织 2.部门 3.个人")
    private Integer objectType;

}
