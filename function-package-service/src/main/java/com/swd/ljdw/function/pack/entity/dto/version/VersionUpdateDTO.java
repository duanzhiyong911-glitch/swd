package com.swd.ljdw.function.pack.entity.dto.version;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本修改入参")
public class VersionUpdateDTO {

    @ApiModelProperty(value = "主键id", required = true)
    private Long versionId;

    @ApiModelProperty(value = "版本名称", required = true)
    private String versionName;

    @ApiModelProperty(value = "版本内容")
    private String versionContent;

    @ApiModelProperty(value = "版本周期更新入参列表", required = true)
    private List<VersionPeriodUpdateDTO> periodUpdateDTOs;

    @ApiModelProperty(value = "功能id列表")
    private List<Long> funcIdList;

    @ApiModelProperty(value = "设备型号ID列表")
    private List<Integer> machineTypeIdList;

}