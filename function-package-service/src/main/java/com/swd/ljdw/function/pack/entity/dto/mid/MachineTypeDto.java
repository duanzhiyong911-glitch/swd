package com.swd.ljdw.function.pack.entity.dto.mid;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zcone
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MachineTypeDto {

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

    public MachineTypeDto(Integer machineTypeId, String machineTypeName) {
        this.machineTypeId = machineTypeId;
        this.machineTypeName = machineTypeName;
    }

}
