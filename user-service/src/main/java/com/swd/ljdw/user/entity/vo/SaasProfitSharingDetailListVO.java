package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "分账明细返参")
public class SaasProfitSharingDetailListVO {

    @ApiModelProperty(value = "主键，分账明细id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "分账订单编号")
    private String profitNo;

    @ApiModelProperty(value = "企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;

    @ApiModelProperty(value = "企业名称")
    private String entName;

    @ApiModelProperty(value = "分账金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal profitAmount;

    @ApiModelProperty(value = "币种")
    private String currency;

    @ApiModelProperty(value = "状态：0.冻结中 1.已解冻 2.解冻失败")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "业务订单号")
    private String busTradeNo;

    @ApiModelProperty(value = "支付者所属企业名称")
    private String payUserBelongEntName;

    @ApiModelProperty(value = "订单金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal orderAmount;

    @ApiModelProperty(value = "订单id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;
}
