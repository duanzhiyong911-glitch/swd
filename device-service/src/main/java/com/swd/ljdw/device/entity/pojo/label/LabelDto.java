package com.swd.ljdw.device.entity.pojo.label;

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
 * 温度设备子标签
 * @TableName label
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelDto {
    /**
     * 主键id
     */
    @ApiModelProperty("标签表主键id")
    private Long labelId;

    /**
     * 标签机载id
     */
    @ApiModelProperty("标签机载id")
    private String tagId;

    /**
     * 子标签昵称
     */
    @ApiModelProperty("子标签昵称")
    private String tagName;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private String createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private String updateTime;


}