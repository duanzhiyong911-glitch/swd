package com.swd.ljdw.user.entity.pojo.cocr;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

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
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="CustomizeUserDTO", description="定制用户表")
public class CustomizeUserDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 定制用户id;主键id，雪花id
     */
    @ApiModelProperty(value = "定制用户id;主键id，雪花id")
    private Long userId;

    /**
     * 定制用户类型-10
     */
    @ApiModelProperty(value = "定制用户类型-10")
    private Integer userType;

    /**
     * 定制用户名称
     */
    @ApiModelProperty(value = "定制用户名称")
    private String userName;

    /**
     * 定制用户密码
     */
    @ApiModelProperty(value = "定制用户密码")
    @JSONField(serialize = false)
    private String password;

    /**
     * 定制用户昵称
     */
    @ApiModelProperty(value = "定制用户昵称")
    private String name;

    /**
     * 联系人
     */
    @ApiModelProperty(value = "联系人")
    private String linkMan;

    /**
     * 联系电话
     */
    @ApiModelProperty(value = "联系电话")
    private String linkPhone;

    /**
     * 邮箱
     */
    @ApiModelProperty(value = "邮箱")
    private String email;

    /**
     * 地址
     */
    @ApiModelProperty(value = "地址")
    private String address;

    /**
     * 头像地址
     */
    @ApiModelProperty(value = "头像地址")
    private String imageURL;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * 是否可用;1.是 0.否
     */
    @ApiModelProperty(value = "是否可用;1.是 0.否")
    private Integer available;

    @ApiModelProperty(value = "token")
    private String token;

    /**
     * 相对UTC时间秒数
     */
    @ApiModelProperty(value = "相对UTC时间秒数")
    private Integer timeZoneSecond;

    /**
     * 客户端语言
     */
    @ApiModelProperty(value = "客户端语言")
    private String lang;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    /**
     * 逻辑删除(0.未删除，1.已删除)
     */
    @ApiModelProperty(value = "逻辑删除(0.未删除，1.已删除)")
    private Integer deleted;




}
