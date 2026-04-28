package com.swd.ljdw.function.pack.entity.pojo.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * c端第三方登录用户信息
 * </p>
 *
 * @author ch
 * @since 2023-09-14
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("client_external_account_info")
public class ClientExternalAccountInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 微信用户昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 微信用户头像
     */
    @TableField("headimgurl")
    private String headimgurl;

    /**
     * 微信用户统一标识。针对一个微信开放平台帐号下的应用，同一用户的unionid是唯一的。
     */
    @TableField("unionid")
    private String unionid;

    /**
     * 类型（0 微信，1Apple）
     */
    @TableField("type")
    private Integer type;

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

    @TableField("email")
    private String email;
}
