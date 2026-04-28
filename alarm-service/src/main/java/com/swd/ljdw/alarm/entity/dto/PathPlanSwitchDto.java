package com.swd.ljdw.alarm.entity.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 路径规划表
 * @date 2022/04/20
 * */
@Data
public class PathPlanSwitchDto {

    private Long id;

    @TableField("name")
    private String name;

}
