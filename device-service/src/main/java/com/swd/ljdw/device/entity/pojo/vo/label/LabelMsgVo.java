package com.swd.ljdw.device.entity.pojo.vo.label;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description LabelMsgDto
 * @Author wangyi
 * @Date 2024-08-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelMsgVo {
    // 设备id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    // 设备名称
    private String machineName;
    // 温度（℃）100倍
    private Integer temperature;
    // 温度1（℃）100倍
    private Integer temperature1;
    // 温度2（℃）100倍
    private Integer temperature2;
    // 温度3（℃）100倍
    private Integer temperature3;
    // 湿度（%）100倍
    private Integer humidity;
    // 电量（%）
    private Integer power;
    // 电压（mV）
    private Integer voltage;
    // 子标签总数
    private Integer labelTotal;
    // 子标签详情列表
    private List<LabelVo> labelList;
    // 组织id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
}
