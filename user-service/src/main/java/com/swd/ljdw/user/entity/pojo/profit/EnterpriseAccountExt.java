package com.swd.ljdw.user.entity.pojo.profit;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 账户扩展信息企业账号
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_enterprise_account_ext")
public class EnterpriseAccountExt implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 企业账户扩展信息id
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
     * 开户许可证路径
     */
    @TableField("account_opening_permit_url")
    private String accountOpeningPermitUrl;

    /**
     * 提现账户名
     */
    @TableField("withdrawal_account_name")
    private String withdrawalAccountName;

    /**
     * 开户行
     */
    @TableField("bank_name")
    private String bankName;

    /**
     * 收款账户
     */
    @TableField("receiving_account")
    private String receivingAccount;

    /**
     * 发票url
     */
    @TableField("invoice_url")
    private String invoiceUrl;

    /**
     * 发票名称
     */
    @TableField("invoice_name")
    private String invoiceName;

    /**
     * 购买方名称
     */
    @TableField("purchaser_name")
    private String purchaserName;

    /**
     * 购买方税号
     */
    @TableField("purchaser_tax_number")
    private String purchaserTaxNumber;

    /**
     * 销售方名称
     */
    @TableField("seller_name")
    private String sellerName;

    /**
     * 销售方税号
     */
    @TableField("seller_tax_number")
    private String sellerTaxNumber;

    /**
     * 税率
     */
    @TableField("tax_rate")
    private String taxRate;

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
