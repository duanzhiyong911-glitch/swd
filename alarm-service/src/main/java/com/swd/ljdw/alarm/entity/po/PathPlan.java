package com.swd.ljdw.alarm.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 路径规划表
 * @date 2022/04/20
 * */
@Data
@TableName("tPathPlan")
public class PathPlan {
    @TableId
    private Long id;
    /** 自编号 */
    private Long xh;
    /** 线宽 */
    @TableField("lineWidth")
    private Integer lineWidth;
    /** 路线颜色 */
    @TableField("lineColor")
    private String lineColor;
    /** 路线里程 */
    @TableField("mileage")
    private Integer mileage;
    /** 路线开始点位精度 */
    @TableField("startLon")
    private Double startLon;
    /** 路线开始点位纬度 */
    @TableField("startLat")
    private Double startLat;
    /** 路线结束点位经度 */
    @TableField("endLon")
    private Double endLon;
    /** 路线结束点位纬度 */
    @TableField("endLat")
    private Double endLat;
    /** 路线开始点位地址 */
    @TableField("startAddress")
    private String startAddress;
    /** 路线结束点位地址 */
    @TableField("endAddress")
    private String endAddress;
    /** 备注 */
    @TableField("remark")
    private String remark;
    /** 用户id */
    @TableField("deptId")
    @Deprecated
    private Long deptId;
    /** 路线类型 */
    @TableField("type")
    private Integer type;
    /** 路线名称 */
    @TableField("name")
    private String name;
    /** 路线点位 */
    @TableField("points")
    private String points;
    /** 创建时间 */
    @TableField("createTime")
    private String createTime;
    /** 更新时间 */
    @TableField("updateTime")
    private String updateTime;
    @TableField("delete_flag")
    private String deleteFlag;

    // 对象id
    @TableField("objectId")
    private Long objectId;

    // 对象类型 1.组织 2.部门 3.个人
    @TableField("objectType")
    private Integer objectType;
}
