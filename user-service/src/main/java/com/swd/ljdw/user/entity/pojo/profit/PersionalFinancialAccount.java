package com.swd.ljdw.user.entity.pojo.profit;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 个人金融账号表（银行卡、支付宝）
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_persional_financial_account")
public class PersionalFinancialAccount implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键
     */
    @TableId("id")
    private Long id;

    /**
     * 个人账号id
     */
    @TableField("persional_account_id")
    private String persionalAccountId;

    /**
     * 类型，1为银行卡，2为支付宝，3为微信（暂不实现）
     */
    @TableField("type")
    private Integer type;

    /**
     * 账号信息（银行卡号，支付宝账号，微信账号）
     */
    @TableField("account_number")
    private String accountNumber;

    /**
     * 银行名称
     */
    @TableField("bank_name")
    private String bankName;

    /**
     * 银行卡图标url
     */
    @TableField("bank_card_url")
    private String bankCardUrl;

    @TableField("is_default_payment")
    private String isDefaultPayment;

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
