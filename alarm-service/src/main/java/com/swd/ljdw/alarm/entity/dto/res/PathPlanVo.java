package com.swd.ljdw.alarm.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * 路径规划表
 * @date 2022/04/20
 * */
@Data
public class PathPlanVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /** 自编号 */
    private Integer xh;
    /** 线宽 */
    private Integer lineWidth;
    /** 路线颜色 */
    private String lineColor;
    /** 路线里程 */
    private Integer mileage;
    /** 路线开始点位精度 */
    private Double startLon;
    /** 路线开始点位纬度 */
    private Double startLat;
    /** 路线结束点位经度 */
    private Double endLon;
    /** 路线结束点位纬度 */
    private Double endLat;
    /** 路线开始点位地址 */
    private String startAddress;
    /** 路线结束点位地址 */
    private String endAddress;
    /** 备注 */
    private String remark;
    /** 用户id */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    /** 路线类型 */
    private Integer type;
    /** 路线名称 */
    private String name;
    /** 路线点位 */
    private String points;
    /**
     * 校验后的路线点位
     * */
    private String pointsC;
    /** 创建时间 */
    private String createTime;
    /** 更新时间 */
    private String updateTime;

    /** 是否绑定告警*/
    private Boolean bound;
}
