package com.swd.ljdw.user.entity.pojo.profit;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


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
@ApiModel(value="RemoteAccountInfoDTO", description="账号信息表")
public class RemoteAccountInfoDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 资金账户id
     */
    @ApiModelProperty(value = "资金账户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 账户名称
     */
    @ApiModelProperty(value = "账户名称")
    private String name;

    /**
     * 服务商id
     */
    @ApiModelProperty(value = "服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long serviceProviderId;

    /**
     * 服务商id
     */
    @ApiModelProperty(value = "服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long bisUserId;

    /**
     * 账号金额
     */
    @ApiModelProperty(value = "账号金额")
    private BigDecimal balance;

    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private String currency;

    /**
     * 状态，0：可用，1：不可用
     */
    @ApiModelProperty(value = "状态，0：可用，1：不可用")
    private Integer status;

    /**
     * 账户类型，1：冻结账户，2：可用账户
     */
    @ApiModelProperty(value = "账户类型，1：冻结账户，2：可用账户")
    private Integer accountType;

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




}
