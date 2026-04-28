package com.swd.ljdw.user.entity.pojo.cocr;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 定制用户设备绑定表
 *
 * @author : icxx
 * @since 2023-08-22
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("customize_user_car_bound")
public class CustomizeUserCarBound implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 定制用户id
     */
    @TableField("userId")
    private Long userId;

    /**
     * 被绑定的设备id
     */
    @TableField("carId")
    private Long carId;

    /**
     * 是否绑定;1.是 0.否
     */
    @TableField("isBound")
    private Integer isBound;

    /**
     * 昵称
     */
    @TableField("nickName")
    private String nickName;

    /**
     * 创建时间
     */
    @TableField("createTime")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField("updateTime")
    private Date updateTime;




}
