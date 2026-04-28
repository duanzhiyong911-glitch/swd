package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 16:05
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("设备类型实体")
public class RemoteMachineTypeResDto {

    @ApiModelProperty(value = "设备类型id")
    private Integer machineTypeId;
    @ApiModelProperty(value = "设备类型名称")
    private String machineTypeName;
    @ApiModelProperty(value = "是否是无线设备")
    private Boolean wireless;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "敏感关键字 以符号 | 作为分割")
    private String sensitive;
    @ApiModelProperty(value = "定位域名")
    private String domainName;
    @ApiModelProperty(value = "定位端口")
    private String locationPort;
    @ApiModelProperty(value = "设备类型 0:其他，1：视频设备")
    private Integer machineType;

}
