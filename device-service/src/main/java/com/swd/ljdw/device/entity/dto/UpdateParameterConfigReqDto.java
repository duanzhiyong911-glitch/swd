package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/11/27
 */
@Data
@ApiModel("更新指令参数配置")
public class UpdateParameterConfigReqDto {
    @ApiModelProperty("参数主键")
    private Long parameterId;
    @ApiModelProperty("参数名称翻译编码")
    private String parameterNameTransCode;
    @ApiModelProperty("参数类型 0:下拉选择 1:开关 2:数值 3:时长 4:文本 5:文本数组 6:时间选择 7:时间选择数组 8:纯展示文本 9:多选 10:密码 11:隐藏值 12:时间段 13:单选 14:日期限制")
    private Integer parameterType;
    @ApiModelProperty("参数键")
    private String parameterKey;

    @ApiModelProperty("带单位限制")
    private List<UnitConstraintReqDto> unitConstraint;
    @ApiModelProperty("限定值")
    private List<LimitValue> limitValue;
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
    @ApiModelProperty("前置描述翻译编码")
    private String preDescTransCode;
    @ApiModelProperty("后置描述翻译编码")
    private String postDescTransCode;
    @ApiModelProperty("参数备注翻译编码")
    private String remarkTransCode;
    @ApiModelProperty("是否必填")
    private Boolean required;
    @ApiModelProperty("排序")
    private Integer sort;
}
