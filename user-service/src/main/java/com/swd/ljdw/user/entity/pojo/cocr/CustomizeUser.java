package com.swd.ljdw.user.entity.pojo.cocr;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 定制用户表
 *
 * @author : icxx
 * @since 2023-08-22
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("customize_user")
public class CustomizeUser implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 定制用户id;主键id，雪花id
     */
    @TableId("userId")
    private Long userId;

    /**
     * 定制用户类型-10
     */
    @TableField("userType")
    private Integer userType;

    /**
     * 定制用户名称
     */
    @TableField("userName")
    private String userName;

    /**
     * 定制用户密码
     */
    @TableField("password")
    private String password;

    /**
     * 定制用户昵称
     */
    @TableField("name")
    private String name;

    /**
     * 联系人
     */
    @TableField("linkMan")
    private String linkMan;

    /**
     * 联系电话
     */
    @TableField("linkPhone")
    private String linkPhone;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 地址
     */
    @TableField("address")
    private String address;

    /**
     * 头像地址
     */
    @TableField("imageURL")
    private String imageURL;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 是否可用;1.是 0.否
     */
    @TableField("available")
    private Integer available;

    /**
     * 相对UTC时间秒数
     */
    @TableField("timeZoneSecond")
    private Integer timeZoneSecond;

    /**
     * 客户端语言
     */
    @TableField("lang")
    private String lang;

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

    /**
     * 逻辑删除(0.未删除，1.已删除)
     */
    @TableField("deleted")
    private Integer deleted;




}
