package com.swd.ljdw.function.pack.entity.dto.versionAgent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本代理配置表新增入参")
public class VersionAgentConfigSaveDTO {

    @ApiModelProperty(value = "企业id")
    private Long entId;

    @ApiModelProperty(value = "版本id")
    private Long versionId;

    @ApiModelProperty(value = "版本代理配置详情新增入参", required = true)
    private List<VersionAgentConfigDetailSaveDTO> agentConfigDetailSaveDTOs;

}