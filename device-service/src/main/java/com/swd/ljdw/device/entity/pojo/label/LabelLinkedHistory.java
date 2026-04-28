package com.swd.ljdw.device.entity.pojo.label;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.swd.ljdw.device.anno.DateTimeFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * 标签关联历史
 * @TableName label_linked_history
 */
@TableName(value ="label_linked_history")
@Data
@Builder
public class LabelLinkedHistory implements Serializable {
    /**
     * 主键
     */
    @ApiModelProperty("主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 链接表主键id
     */
    @TableField(value = "link_id")
    private Long linkId;
    
    /**
     * 子标签id
     */
    @TableField(value = "tag_id")
    private String tagId;

    /**
     * 标签表主键id
     */
    @ApiModelProperty("标签表主键id")
    @TableField(value = "label_id")
    private Long labelId;

    /**
     * 子标签历史昵称
     */
    @ApiModelProperty("子标签历史昵称")
    @TableField(value = "tag_name")
    private String tagName;

    /**
     * 设备id
     */
    @ApiModelProperty("设备id")
    @TableField(value = "car_id")
    private Long carId;

    /**
     * 关联状态（0，已取消；1，关联中）
     */
    @ApiModelProperty("关联状态（0，已取消；1，关联中）")
    @TableField(value = "status")
    private Integer status;

    /**
     * 关联时间UTC0
     */
    @ApiModelProperty("关联时间UTC0")
    @TableField(value = "create_time")
    @DateTimeFormat
    private String createTime;

    /**
     * 取消关联时间UTC0
     */
    @ApiModelProperty("取消关联时间UTC0")
    @TableField(value = "cancel_time")
    @DateTimeFormat
    private String cancelTime;

    /**
     * 操作用户id
     */
    @ApiModelProperty("操作用户id")
    @TableField(value = "fk_id")
    private Long fkId;

    /**
     * 用户类型
     */
    @ApiModelProperty("用户类型")
    @TableField(value = "fk_id_type")
    private Integer fkIdType;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}