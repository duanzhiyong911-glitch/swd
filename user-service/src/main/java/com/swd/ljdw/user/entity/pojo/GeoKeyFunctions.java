package com.swd.ljdw.user.entity.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * geoKey功能配置表
 * @author 20438
 * @TableName tgeokey_functions
 */
@TableName(value ="tgeokey_functions")
@Data
public class GeoKeyFunctions implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联tgeoKey表
     */
    @TableField(value = "geoKeyId")
    private Integer geoKeyId;

    /**
     * 功能ID
     */
    @TableField(value = "function_id")
    private Integer functionId;

}