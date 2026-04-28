package com.swd.ljdw.user.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "分账明细表")
@TableName(value = "t_saas_profit_sharing_detail")
public class SaasProfitSharingDetail {

    @ApiModelProperty(value = "主键，分账明细id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "分账订单编号")
    @TableField(value = "profit_no")
    private String profitNo;

    @ApiModelProperty(value = "订单id")
    @TableField(value = "order_id")
    private Long orderId;

    @ApiModelProperty(value = "企业id")
    @TableField(value = "ent_id")
    private Long entId;

    @ApiModelProperty(value = "企业名称")
    @TableField(value = "ent_name")
    private String entName;

    @ApiModelProperty(value = "分账总额")
    @TableField(value = "total_amount")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "本次分账金额")
    @TableField(value = "amount")
    private BigDecimal amount;

    @ApiModelProperty(value = "币种")
    @TableField(value = "currency")
    private String currency;

    @ApiModelProperty(value = "状态：0.冻结中 1.已解冻 2.解冻失败")
    @TableField(value = "status")
    private Integer status;

//    @ApiModelProperty(value = "设备imei号")
//    @TableField(value = "imei")
//    private String imei;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    public SaasProfitSharingDetail(String profitNo, Long orderId, Long entId, String entName, BigDecimal totalAmount, BigDecimal amount, String currency, Integer status) {
        this.profitNo = profitNo;
        this.orderId = orderId;
        this.entId = entId;
        this.entName = entName;
        this.totalAmount = totalAmount;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
    }

}
