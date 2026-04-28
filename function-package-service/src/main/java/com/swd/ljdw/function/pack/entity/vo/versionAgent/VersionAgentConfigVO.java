package com.swd.ljdw.function.pack.entity.vo.versionAgent;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本代理配置表返参")
public class VersionAgentConfigVO {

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

    @ApiModelProperty(value = "企业层级")
    private Integer entLevel;

    @ApiModelProperty(value = "企业父级id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entParentId;

    @ApiModelProperty(value = "版本id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long versionId;

    @ApiModelProperty(value = "版本名称")
    private String versionName;

    @ApiModelProperty(value = "版本类型：1.免费使用 2.付费购买")
    private Integer versionType;

    @ApiModelProperty(value = "版本周期和版本代理配置详情返参列表")
    private List<PeriodAndAgentDetailVO> periodAndDetailVOList;

    @ApiModelProperty("子节点")
    private List<VersionAgentConfigVO> childList;
}