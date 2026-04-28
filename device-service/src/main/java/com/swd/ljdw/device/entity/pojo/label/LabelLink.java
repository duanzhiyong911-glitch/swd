package com.swd.ljdw.device.entity.pojo.label;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 设备与子标签连接表
 * @TableName label_link
 */
@TableName(value ="label_link")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelLink implements Serializable {
    /**
     * 主键id
     */
    @ApiModelProperty("主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备id
     */
    @ApiModelProperty("设备carId")
    @TableField(value = "car_id")
    private Long carId;

    /**
     * 标签表主键id
     */
    @ApiModelProperty("标签表主键id")
    @TableField(value = "label_id")
    private Long labelId;

    /**
     * 创建时间，排序用
     */
    @ApiModelProperty("创建时间，排序用")
    @TableField(value = "create_time")
    private String createTime;

    /**
     * 子标签唯一id，用于redis储存
     */
    @TableField(exist = false)
    private String tagId;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}