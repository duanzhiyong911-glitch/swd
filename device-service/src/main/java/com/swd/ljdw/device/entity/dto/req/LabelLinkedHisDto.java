package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description LabelLinkedHisDto
 * @Author wangyi
 * @Date 2024-08-07
 */
@Data
public class LabelLinkedHisDto {
    // 设备id
    @ApiModelProperty(value = "设备id")
    private Long carId;
    // 子标签labelId
    @ApiModelProperty(value = "子标签labelId")
    private Long labelId;
    // 目标用户id（不传则默认当前用户）
    @ApiModelProperty(value = "目标组织id（不传则默认当前用户组织）")
    private Long targetEntId;
    // 关联状态（0，已取消；1，关联中）不传则全部
    @ApiModelProperty(value = "关联状态（0，已取消；1，关联中）不传则全部")
    private Integer status;
    // 关联开始时间UTC0
    @ApiModelProperty(value = "关联开始时间UTC0")
    private String startTime;
    // 关联结束时间UTC0
    @ApiModelProperty(value = "关联结束时间UTC0")
    private String endTime;
    @ApiModelProperty(value = "数量", example = "20")
    private Integer pageSize;
    @ApiModelProperty(value = "页码", example = "1")
    private Integer pageIndex;
}
