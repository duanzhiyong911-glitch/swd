package com.swd.ljdw.function.pack.entity.dto.mid;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本代理配置")
public class VersionAgentConfigDTO {

    @ApiModelProperty(value = "主键id")
    private Long id;

    @ApiModelProperty(value = "企业id")
    private Long entId;

    @ApiModelProperty(value = "企业类型")
    private Integer entType;

    @ApiModelProperty(value = "企业名称")
    private String entName;

    @ApiModelProperty(value = "企业父级id")
    private Long entParentId;

    @ApiModelProperty(value = "版本id")
    private Long versionId;

    @ApiModelProperty(value = "是否上架")
    private Integer onSale;

    @ApiModelProperty(value = "版本代理配置详情")
    private List<VersionAgentConfigDetailDTO> agentConfigDetailDTOs;

}
