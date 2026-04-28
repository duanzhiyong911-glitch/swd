package com.swd.ljdw.function.pack.entity.vo.version;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Deprecated
@Data
@ApiModel(value = "版本功能规则返参")
public class VersionFunctionRuleVO {

    @ApiModelProperty(value = "主键")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long ruleId;

    @ApiModelProperty(value = "版本id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long versionId;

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