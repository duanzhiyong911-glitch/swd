package com.swd.ljdw.function.pack.entity.dto.version;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "保存版本与型号关系入参")
public class SaveVersionMachineDTO {

    @ApiModelProperty(value = "版本ID", required = true)
    private Long versionId;

    @ApiModelProperty(value = "设备类型IDj集合", required = true)
    private List<Integer> machineTypeIds;


}