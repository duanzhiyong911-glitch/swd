package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CarUpgradeVO {
    @ApiModelProperty(value = "升级批次id", dataType = "Long")
    private Long upgradeBatch;
    @ApiModelProperty(value = "操作客户id", dataType = "Long")
    private Long operateEntId;
    @ApiModelProperty(value = "操作客户名称", dataType = "String")
    private String operateEntName;
    @ApiModelProperty(value = "操作用户id", dataType = "Long")
    private Long operateUserId;
    @ApiModelProperty(value = "操作用户名称", dataType = "String")
    private String operateUserName;
    @ApiModelProperty(value = "升级设备总数", dataType = "Integer")
    private Integer upgradeCount;
    @ApiModelProperty(value = "创建时间", dataType = "String")
    private String createTime;
    @ApiModelProperty(value = "更新时间", dataType = "String")
    private String updateTime;

}
