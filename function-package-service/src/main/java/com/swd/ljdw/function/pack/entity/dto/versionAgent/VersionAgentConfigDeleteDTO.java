package com.swd.ljdw.function.pack.entity.dto.versionAgent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本代理配置表删除入参")
public class VersionAgentConfigDeleteDTO {

    @ApiModelProperty(value = "saas-版本代理配置主键id", required = true)
    private Long id;

}