package com.swd.ljdw.function.pack.entity.dto.version;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "删除版本与型号关系入参")
public class DeleteVersionMachineDTO {

    @ApiModelProperty(value = "版本ID", required = true)
    private Long versionId;

    @ApiModelProperty(value = "设备类型ID", required = true)
    private Integer machineTypeId;


}