package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DeviceListVO {
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty(value = "服务状态：1.付费（服务激活） 2.已激活未付费（服务未激活）")
    private Integer serviceStatus;
    @ApiModelProperty("设备型号")
    private String machineType;
    @ApiModelProperty("代理商名称")
    private String userName;
    @ApiModelProperty(value = "服务到期时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String expTime;
    @ApiModelProperty(value = "绑定时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String bindingTime;
    @ApiModelProperty("服务商账号")
    private String serviceProviderAccount;
}
