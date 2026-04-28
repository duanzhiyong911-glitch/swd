package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "账户信息返参")
public class SaasAccountInfoVO {

    @ApiModelProperty(value = "账户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "账户名称")
    private String name;

    @ApiModelProperty(value = "企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;

    @ApiModelProperty(value = "账号金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal balance;

    @ApiModelProperty(value = "币种：CNY,USD")
    private String currency;

    @ApiModelProperty(value = "是否可用状态：0.可用 1.不可用")
    private Integer status;

    @ApiModelProperty(value = "账户类型：1.冻结账户 2.可用账户")
    private Integer accountType;

    @ApiModelProperty(value = "逻辑删除：1.是 0.否")
    private Integer deleted;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

}
