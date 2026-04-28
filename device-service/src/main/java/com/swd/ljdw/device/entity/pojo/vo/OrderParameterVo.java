package com.swd.ljdw.device.entity.pojo.vo;

import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.*;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Data
@ApiModel(description = "指令参数")
public class OrderParameterVo {
    @ApiModelProperty("指令参数id")
    private String parameterId;
    @ApiModelProperty("指令参数名称")
    private String parameterName;
    @ApiModelProperty("指令参数类型（0:下拉选择 1:开关 2:数值 3:时长 4:文本 5:文本数组 6:时间选择 7:时间选择数组 8:纯展示文本 9:多选 10:密码 11:隐藏值）")
    private Integer parameterType;
    @ApiModelProperty("指令参数键-用于指令回显和获取白话文")
    private String parameterKey;
    @ApiModelProperty("指令参数值信息（下拉选择:{值:选项展示文本} 开关:暂无限制 数值:{范围起始值:范围截止值} 时长:{范围起始值:范围截止值} 文本:暂无限制 文本数组:{数量范围起始值:数量范围截止值} 时间选择:暂无限制 时间选择数组:{数量范围起始值:数量范围截止值} 纯展示文本:暂无限制 多选:{值:选项展示文本} 密码:暂无限制 隐藏值:{键:值}）")
    private Map<String, String> parameterValueInfo;
    @ApiModelProperty("指令参数备注")
    private String remark;
    @ApiModelProperty("指令参数排序")
    private Integer sort;
    @ApiModelProperty("子参数集合, key为父参数取值, value为对应取值时展示的子参数")
    private Map<String, List<OrderParameterVo>> childParameterMap;
    @ApiModelProperty("回显值")
    private String echoValue;

    public void addChildParameter(String conditionValue, OrderParameterVo orderParameterVo) {
        if (Objects.isNull(childParameterMap)) {
            childParameterMap = new HashMap<>();
        }
        for (String value : conditionValue.split(",")) {
            if (StrUtil.isBlank(value)) {
                continue;
            }
            List<OrderParameterVo> orderParameterVoList = childParameterMap.computeIfAbsent(value, (key) -> new LinkedList<>());
            orderParameterVoList.add(orderParameterVo);
        }
    }
}
