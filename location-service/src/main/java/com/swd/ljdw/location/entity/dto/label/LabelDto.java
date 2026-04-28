package com.swd.ljdw.location.entity.dto.label;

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
@AllArgsConstructor
@NoArgsConstructor
public class LabelDto implements Serializable {
    /**
     * 主键id
     */
    private Long labelId;

    /**
     * 标签机载id
     */
    private String tagId;

    /**
     * 子标签昵称
     */
    private String tagName;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 更新时间
     */
    private String updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}