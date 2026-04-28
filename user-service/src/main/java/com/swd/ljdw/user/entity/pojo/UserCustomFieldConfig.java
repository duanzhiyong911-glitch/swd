package com.swd.ljdw.user.entity.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author lrk
 * @date 2025/12/10
 */
@Data
@NotNull
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_user_custom_field_config")
public class UserCustomFieldConfig {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "fk_id")
    private Long fkId;

    @TableField(value = "fk_id_type")
    private Integer fkIdType;

    @TableField(value = "module_type")
    private Integer moduleType;

    @TableField(value = "title")
    private Integer title;

    @TableField(value = "sub_title")
    private Integer subTitle;

    @TableField(value = "bottom_content")
    private Integer bottomContent;

    @TableField(value = "sensor")
    private String sensor;

    @TableField(value = "open_sensor")
    private String openSensor;

    /**
     * 自定义配置端0：app端;1：pc端
     */
    @TableField(value = "config_type")
    private Integer configType;

    @TableField(value = "createTime")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;



}
