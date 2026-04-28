package com.swd.ljdw.device.entity.pojo.vo.label;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description LabelLinkedHisVo
 * @Author wangyi
 * @Date 2024-08-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelLinkedHisVo {
    // 设备id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    // 子标签id
    private String tagId;
    // 子标签历史昵称
    private String tagName;
    // 设备名称
    private String machineName;
    // imei号
    private String imei;
    // 关联状态（0，已取消；1，关联中）
    private Integer status;
    // 关联时间UTC0
    private String createTime;
    // 取消关联时间UTC0
    private String cancelTime;
}
