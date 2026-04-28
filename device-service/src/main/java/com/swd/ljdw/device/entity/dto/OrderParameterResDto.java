package com.swd.ljdw.device.entity.dto;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.device.constant.RuleType;
import com.swd.ljdw.device.entity.po.TerminalOrderParameter;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.util.*;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Data
@ApiModel(description = "指令参数")
public class OrderParameterResDto {
    @ApiModelProperty("指令参数id")
    private String parameterId;
    @ApiModelProperty("指令参数名称")
    private String parameterName;
    @ApiModelProperty("指令参数类型（0:下拉选择 1:开关 2:数值 3:时长 4:文本 5:文本数组 6:时间选择 7:时间选择数组 8:纯展示文本 9:多选 10:密码 11:隐藏值 12:时间段 13:单选 14:日期限制）")
    private Integer parameterType;
    @ApiModelProperty("指令参数键-用于指令回显和获取白话文")
    private String parameterKey;
    @ApiModelProperty("前置描述")
    private String preDesc;
    @ApiModelProperty("后置描述")
    private String postDesc;
    @ApiModelProperty("指令参数备注")
    private String remark;
    @ApiModelProperty("是否必填")
    private Boolean required;
    @ApiModelProperty("指令参数排序")
    private Integer sort;
    @ApiModelProperty("回显值")
    private String echoValue;
    @ApiModelProperty("占位符")
    private String placeHolder;

    @ApiModelProperty("带单位限定值列表，仅时长类型(前端带单位转换)存在此参数")
    private List<UnitConstraint> unitConstraintList;

    @ApiModelProperty("限定值列表，仅下拉选择/多选类型存在此参数")
    private List<LimitValue> limitValueList;

    @ApiModelProperty("取值范围起始值，仅数值类型存在此参数")
    private String valueStartRange;
    @ApiModelProperty("取值范围截止值，仅数值类型存在此参数")
    private String valueEndRange;

    @ApiModelProperty("数组数量范围起始值，仅文本数组/时间选择数组类型存在此参数")
    private Integer countStartRange;
    @ApiModelProperty("数组数量范围截止值，仅文本数组/时间选择数组类型存在此参数")
    private Integer countEndRange;

    @ApiModelProperty("开关值是否反转")
    private Boolean reversed;

    private OrderParameterResDto(TerminalOrderParameter parameter, Map<String, String> paramKv) {
        this.parameterId = Objects.toString(parameter.getParameterId());
        this.parameterName = parameter.getParameterNameTransCode();
        this.parameterType = parameter.getParameterType();
        this.parameterKey = parameter.getParameterKey();
        this.preDesc = parameter.getPreDescTransCode();
        this.postDesc = parameter.getPostDescTransCode();
        this.remark = parameter.getRemarkTransCode();
        this.required = parameter.getRequired();
        this.sort = parameter.getSort();
        this.echoValue = paramKv.getOrDefault(parameter.getParameterKey(), parameter.getDefaultValue());
        this.placeHolder = parameter.getPlaceHolder();
    }

    public static OrderParameterResDto getInstance(TerminalOrderParameter parameter, Map<String, String> paramKv) {
        OrderParameterResDto orderParameterResDto = new OrderParameterResDto(parameter, paramKv);
        String rule = parameter.getRule();
        if (StringUtils.isNotBlank(rule)) {
            RuleType.setAllRule(rule, orderParameterResDto);
        }
        return orderParameterResDto;
    }

    public static void transferAll(List<OrderParameterResDto> orderParameterResDtoList, Map<Integer, String> transMap) {
        for (OrderParameterResDto orderParameterVo : orderParameterResDtoList) {
            orderParameterVo.transfer(transMap);
        }
    }

    private void transfer(Map<Integer, String> transMap) {
        setPreDesc(Objects.isNull(getPreDesc()) ? null : transMap.get(NumberUtils.toInt(getPreDesc(), 0)));
        setPostDesc(Objects.isNull(getPostDesc()) ? null : transMap.get(NumberUtils.toInt(getPostDesc(), 0)));
        setRemark(Objects.isNull(getRemark()) ? null : transMap.get(NumberUtils.toInt(getRemark(), 0)));
        setParameterName(Objects.isNull(getParameterName()) ? null : transMap.get(NumberUtils.toInt(getParameterName(), 0)));
        UnitConstraint.transferAll(getUnitConstraintList(), transMap);
        LimitValue.transferAll(getLimitValueList(), transMap);
    }
}
