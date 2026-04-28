package com.swd.ljdw.function.pack.entity.pojo.pet;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 实体对象
 *
 * @author : icxx
 * @version 1.0
 * @since 2023-08-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_pet")
public class Pet implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    @TableId("id")
    private Long id;

    /**
     * imei号
     */
    @TableField("imei")
    private String imei;

    /**
     * 宠物名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 宠物年龄
     */
    @TableField(value = "age")
    private String age;

    /**
     * 宠物体重
     */
    @TableField(value = "weight")
    private String weight;

    /**
     * 联系电话
     */
    @TableField(value = "phone")
    private String phone;

    /**
     * 宠物类型
     */
    @TableField(value = "type")
    private String type;


    /**
     * 图片路径
     */
    @TableField(value = "image_url")
    private String imageUrl;


    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;


}
