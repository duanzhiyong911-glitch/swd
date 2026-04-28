package com.swd.ljdw.function.pack.entity.pojo.activity;

import com.baomidou.mybatisplus.annotation.IdType;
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
 * @since 2023-10-13
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_buried_scene")
public class BuriedScene implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动id
     */
    @TableField("activity_id")
    private Long activityId;

    @TableField("layout_type")
    private Integer layoutType;

    /**
     * 布局id
     */
    @TableField("layout_id")
    private Long layoutId;

    /**
     * 埋点场景
1： 开启亲友守护
     */
    @TableField("buried_scene")
    private Integer buriedScene;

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
