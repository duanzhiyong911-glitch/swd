package com.swd.ljdw.general.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 系统字典表
 * @TableName sys_dict
 */
@TableName(value ="sys_dict")
@Data
public class SysDict implements Serializable {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 父级字典ID
     */
    @TableField(value = "parent_id")
    private Long parentId;

    /**
     * 字典编码
     */
    @TableField(value = "code")
    private String code;

    /**
     * 字典分组编码（树标识）
     */
    @TableField(value = "group_code")
    private String groupCode;

    /**
     * 字典类型：0-系统字典,1-业务字典
     */
    @TableField(value = "type")
    private Integer type;

    /**
     * 字典名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 字典值
     */
    @TableField(value = "value")
    private String value;

    /**
     * 翻译编码
     */
    @TableField(value = "trans_code")
    private Integer transCode;

    /**
     * 扩展信息（前端样式等）
     */
    @TableField(value = "extra")
    private String extra;

    /**
     * 排序序号
     */
    @TableField(value = "sort")
    private Integer sort;

    /**
     * 状态：0-禁用,1-启用
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}