package com.swd.ljdw.function.pack.entity.vo.versionAgent;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本代理配置，查询版本列表返参")
public class VersionAgentConfigQueryListVO {

    @ApiModelProperty(value = "主键id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;

    @ApiModelProperty(value = "企业类型")
    private Integer entType;

    @ApiModelProperty(value = "企业名称")
    private String entName;

    @ApiModelProperty(value = "企业父级id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entParentId;

    @ApiModelProperty(value = "版本id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long versionId;

}
