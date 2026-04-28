package com.swd.ljdw.user.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2024/6/28
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("设备类型响应实体")
public class MachineTypeResDto {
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

    // TODO 查询逻辑待补充
    @ApiModelProperty(value = "功能列表")
    private List<MachineFunctionResDto> functionList;
}
