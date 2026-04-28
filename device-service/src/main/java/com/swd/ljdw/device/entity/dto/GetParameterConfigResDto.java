package com.swd.ljdw.device.entity.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/11/29
 */
@Data
@ApiModel("指令参数配置")
public class GetParameterConfigResDto {
    @ApiModelProperty("参数主键")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parameterId;
    @ApiModelProperty("参数名称")
    private String parameterName;
    @ApiModelProperty("参数类型 0:下拉选择 1:开关 2:数值 3:时长 4:文本 5:文本数组 6:时间选择 7:时间选择数组 8:纯展示文本 9:多选 10:密码 11:隐藏值 12:时间段 13:单选 14:日期限制")
    private Integer parameterType;
    @ApiModelProperty("参数键")
    private String parameterKey;

    @ApiModelProperty("带单位限制")
    private List<UnitConstraintResDto> unitConstraint;
    @ApiModelProperty("限定值")
    private List<LimitValueResDto> limitValue;
    @ApiModelProperty("取值范围")
    private Range valueRange;
    @ApiModelProperty("数量范围")
    private Range countRange;

    @ApiModelProperty("时间格式化")
    private String timeFormat;
    @ApiModelProperty("数组格式化")
    private ArrFormat arrFormat;
    @ApiModelProperty("文本格式化")
    private StrFormat strFormat;
    @ApiModelProperty("文本映射")
    private Map<String, String> strMap;

    @ApiModelProperty("默认值")
    private String defaultValue;
    @ApiModelProperty("占位符")
    private String placeHolder;
    @ApiModelProperty("前置描述")
    private String preDesc;
    @ApiModelProperty("后置描述")
    private String postDesc;
    @ApiModelProperty("参数备注")
    private String remark;
    @ApiModelProperty("是否必填")
    private Boolean required;
    @ApiModelProperty("排序")
    private Integer sort;
}
