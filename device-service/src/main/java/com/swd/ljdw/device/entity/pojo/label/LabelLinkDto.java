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
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelLinkDto {
    /**
     * 主键id
     */
    @ApiModelProperty("主键id")
    private Long id;

    /**
     * 设备id
     */
    @ApiModelProperty("设备carId")
    private Long carId;

    /**
     * 标签表主键id
     */
    @ApiModelProperty("标签表主键id")
    private Long labelId;

    /**
     * 创建时间，排序用
     */
    @ApiModelProperty("创建时间，排序用")
    private String createTime;

}