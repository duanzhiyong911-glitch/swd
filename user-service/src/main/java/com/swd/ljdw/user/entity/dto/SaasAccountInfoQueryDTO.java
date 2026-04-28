package com.swd.ljdw.user.entity.dto;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "账户信息表查询入参")
public class SaasAccountInfoQueryDTO extends TimeRangePageDto {

    @ApiModelProperty(value = "账户id")
    private Long id;

    @ApiModelProperty(value = "账户名称")
    private String accountName;

    @ApiModelProperty(value = "企业id")
    private Long entId;

    @ApiModelProperty(value = "账号金额")
    private BigDecimal balance;

    @ApiModelProperty(value = "币种：CNY,USD")
    private String currency;

    @ApiModelProperty(value = "是否可用状态：1.可用 0.不可用")
    private Integer status;

    @ApiModelProperty(value = "账户类型：1.冻结账户 2.可用账户")
    private Integer accountType;

    @ApiModelProperty(value = "逻辑删除：1.是 0.否")
    private Integer deleted;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}