package com.swd.ljdw.user.entity.pojo.profit;


import com.baomidou.mybatisplus.annotation.*;
import com.swd.ljdw.commons.constant.AccountConstant;
import com.swd.ljdw.commons.constant.CurrencyEnum;
import com.swd.ljdw.user.entity.po.Enterprise;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 账号信息表
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_account_info")
public class AccountInfo implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 资金账户id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 账户名称
     */
    @TableField("name")
    private String name;

    /**
     * 服务商id
     */
    @TableField("ent_id")
    private Long entId;
//
//    /**
//     * 服务商id
//     */
//    @TableField("bis_user_id")
//    private Long bisUserId;

    /**
     * 账号金额
     */
    @TableField("balance")
    private BigDecimal balance;

    /**
     * 币种
     */
    @TableField("currency")
    private String currency;

    /**
     * 状态，0：可用，1：不可用
     */
    @TableField("status")
    private Integer status;

    /**
     * 账户类型，1：冻结账户，2：可用账户
     */
    @TableField("account_type")
    private Integer accountType;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
    /**
     * 逻辑删除(0.未删除，1.已删除)
     */
    @TableLogic
    private Integer deleted;

    public static List<AccountInfo> createAccountInfoForEnterprise(Enterprise enterprise) {
        // 可用账户
        AccountInfo availableAccountInfo = new AccountInfo();
        availableAccountInfo.setName(enterprise.getEntName());
        availableAccountInfo.setEntId(enterprise.getEntId());
        availableAccountInfo.setBalance(BigDecimal.ZERO);
        availableAccountInfo.setCurrency(CurrencyEnum.CNY.getCurrency());
        availableAccountInfo.setStatus(AccountConstant.ACCOUNT_STATUS_ENABLE);
        availableAccountInfo.setAccountType(AccountConstant.ACCOUNT_TYPE_AVAILABLE);
        availableAccountInfo.setDeleted(0);
        // 冻结账户
        AccountInfo freezenAccountInfo = new AccountInfo();
        freezenAccountInfo.setName(enterprise.getEntName());
        freezenAccountInfo.setEntId(enterprise.getEntId());
        freezenAccountInfo.setBalance(BigDecimal.ZERO);
        freezenAccountInfo.setCurrency(CurrencyEnum.CNY.getCurrency());
        freezenAccountInfo.setStatus(AccountConstant.ACCOUNT_STATUS_ENABLE);
        freezenAccountInfo.setAccountType(AccountConstant.ACCOUNT_TYPE_FROZEN);
        freezenAccountInfo.setDeleted(0);
        return Arrays.asList(availableAccountInfo, freezenAccountInfo);
    }
}
