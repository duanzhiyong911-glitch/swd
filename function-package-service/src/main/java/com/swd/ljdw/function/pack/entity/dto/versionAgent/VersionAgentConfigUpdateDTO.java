package com.swd.ljdw.function.pack.entity.dto.versionAgent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本代理配置表修改入参")
public class VersionAgentConfigUpdateDTO {

    @ApiModelProperty(value = "主键id", required = true)
    private Long id;

    @ApiModelProperty(value = "企业id", required = true)
    private Long entId;

    @ApiModelProperty(value = "版本id")
    private Long versionId;

    @ApiModelProperty(value = "版本代理配置详情修改入参", required = true)
    private List<VersionAgentConfigDetailUpdateDTO> agentConfigDetailUpdateDTOs;

}