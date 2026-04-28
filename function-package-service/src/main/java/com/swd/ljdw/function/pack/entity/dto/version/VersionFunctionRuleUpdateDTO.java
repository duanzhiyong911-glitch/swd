package com.swd.ljdw.function.pack.entity.dto.version;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Deprecated
@Data
@ApiModel(value = "版本功能规则修改入参")
public class VersionFunctionRuleUpdateDTO {

    @ApiModelProperty(value = "主键")
    private Long ruleId;

    @ApiModelProperty(value = "有效时长")
    private String validDuration;

    @ApiModelProperty(value = "生效规则")
    private Integer validDurationUnit;

    @ApiModelProperty(value = "按月计算")
    private Integer calculateByMonth;

    @ApiModelProperty(value = "功能参数")
    private String param;

    @ApiModelProperty(value = "生效类型")
    private Integer validType;

    @ApiModelProperty(value = "备注")
    private String remark;

}