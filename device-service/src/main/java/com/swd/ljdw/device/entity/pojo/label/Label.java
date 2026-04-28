package com.swd.ljdw.device.entity.pojo.label;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * 温度设备子标签
 * @TableName label
 */
@TableName(value ="label")
@Data
@Builder
public class Label implements Serializable {
    /**
     * 主键id
     */
    @ApiModelProperty("标签表主键id")
    @TableId(value = "label_id")
    private Long labelId;

    /**
     * 标签机载id
     */
    @ApiModelProperty("标签机载id")
    @TableField(value = "tag_id")
    private String tagId;

    /**
     * 子标签昵称
     */
    @ApiModelProperty("子标签昵称")
    @TableField(value = "tag_name")
    private String tagName;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField(value = "create_time")
    private String createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @TableField(value = "update_time")
    private String updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}