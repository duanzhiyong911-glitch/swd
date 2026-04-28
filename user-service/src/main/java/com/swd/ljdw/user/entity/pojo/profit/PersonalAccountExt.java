package com.swd.ljdw.user.entity.pojo.profit;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 账号信息扩展个人账号
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_personal_account_ext")
public class PersonalAccountExt implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 个人账户扩展信息id
     */
    @TableId("id")
    private Long id;

    /**
     * 服务商id
     */
    @TableField("service_provider_id")
    private Long serviceProviderId;

    /**
     * B端用户id
     */
    @TableField("bis_user_id")
    private Long bisUserId;

    /**
     * 收款人
     */
    @TableField("receiver")
    private String receiver;

    /**
     * 身份证-正面路径
     */
    @TableField("idcard_front_url")
    private String idcardFrontUrl;

    /**
     * 身份证-反面路径
     */
    @TableField("idcard_back_url")
    private String idcardBackUrl;

    /**
     * 法定代表人身份证号码
     */
    @TableField("idcard_number")
    private String idcardNumber;

    /**
     * 当前时刻手机号（仅作变更记录显示用）
     */
    @TableField("current_phone")
    private String currentPhone;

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

    /**
     * 逻辑删除(0.未删除，1.已删除)
     */
    @TableField("deleted")
    private Integer deleted;




}
