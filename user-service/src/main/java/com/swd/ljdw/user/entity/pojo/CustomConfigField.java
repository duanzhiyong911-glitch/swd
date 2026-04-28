package com.swd.ljdw.user.entity.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 自定义配置字段表实体类
 * 用于存储系统中所有可自定义配置的字段信息，包括字段名称、说明、示例值等
 *
 * @author yanliang
 * @date 2026-01-15 16:47
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_custom_config_field")
public class CustomConfigField {

    /**
     * 主键ID，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 字段枚举ID，对应CustomConfigurationFieldDictEnum中的id值
     */
    @TableField(value = "field_id")
    private Integer fieldId;

    /**
     * 字段名称
     */
    @TableField(value = "field_name")
    private String fieldName;

    /**
     * 字段名称翻译码，用于国际化
     */
    @TableField(value = "field_name_trans_code")
    private Integer fieldNameTransCode;


    /**
     * 字段说明，详细描述字段的用途
     */
    @TableField(value = "field_desc")
    private String fieldDesc;

    /**
     * 字段说明翻译码，用于国际化
     */
    @TableField(value = "field_desc_trans_code")
    private Integer fieldDescTransCode;

    /**
     * 字段值示例，展示该字段的典型值
     */
    @TableField(value = "value_example")
    private String valueExample;

    /**
     * 字段值示例翻译码，用于国际化
     */
    @TableField(value = "value_example_trans_code")
    private Integer valueExampleTransCode;

    /**
     * 图标URL，用于在UI中展示字段的图标(用于app端使用)
     */
    @TableField(value = "icon_url")
    private String iconUrl;

    /**
     * PC端图标URL，用于在PC端展示字段的图标
     */
    @TableField(value = "pc_icon_url")
    private String pcIconUrl;

    /**
     * 【监控列表】是否默认开启该传感器，0：关闭；1：开启
     */
    @TableField(value = "is_list_open_sensor")
    private Boolean isListOpenSensor;

    /**
     * 【监控地图】是否默认开启该传感器，0：关闭；1：开启
     */
    @TableField(value = "is_map_open_sensor")
    private Boolean isMapOpenSensor;

    /**
     * 创建时间，默认当前时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间，默认当前时间，每次更新时自动更新
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 字段配置显示位置 1标题 2副标题 3底部内容 4传感器 5基础信息 6工具浮窗
     */
    @TableField(exist = false)
    private Integer displayLocation;

}