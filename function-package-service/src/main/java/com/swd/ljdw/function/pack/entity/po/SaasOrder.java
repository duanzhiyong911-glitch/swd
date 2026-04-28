package com.swd.ljdw.function.pack.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "saas-订单")
@TableName(value = "t_saas_order")
public class SaasOrder {

    @ApiModelProperty(value = "订单id")
    @TableId(value = "order_id", type = IdType.ASSIGN_ID)
    private Long orderId;

    @ApiModelProperty(value = "业务订单号")
    @TableField(value = "bus_trade_no")
    private String busTradeNo;

    @ApiModelProperty(value = "支付id")
    @TableField(value = "pay_id")
    private Long payId;
    
    @ApiModelProperty(value = "支付类型：3.点卡支付 2.付费支付 1.免支付")
    @TableField(value = "pay_type")
    private Integer payType;

    @ApiModelProperty(value = "车辆批次id")
    @TableField(value = "car_batch_id")
    private Long carBatchId;
    
    @ApiModelProperty(value = "目标组织id")
    @TableField(value = "target_ent_id")
    private Long targetEntId;
    
    @ApiModelProperty(value = "目标组织姓名")
    @TableField(value = "target_ent_name")
    private String targetEntName;

    @ApiModelProperty(value = "支付者id")
    @TableField(value = "pay_user_id")
    private Long payUserId;

    @ApiModelProperty(value = "支付者名称")
    @TableField(value = "pay_user_name")
    private String payUserName;

    @ApiModelProperty(value = "支付者所属企业id")
    @TableField(value = "pay_parent_id")
    private Long payParentId;

    @ApiModelProperty(value = "支付者所属企业名称")
    @TableField(value = "pay_parent_name")
    private String payParentName;

    @ApiModelProperty(value = "支付对象")
    @TableField(value = "pay_object")
    private Long payObject;

    @ApiModelProperty(value = "版本日志id")
    @TableField(value = "order_version_log_id")
    private Long orderVersionLogId;

    @ApiModelProperty(value = "版本id")
    @TableField(value = "version_id")
    private Long versionId;

    @ApiModelProperty(value = "版本名称")
    @TableField(value = "version_name")
    private String versionName;

    @ApiModelProperty(value = "订单金额")
    @TableField(value = "amount")
    private BigDecimal amount;

    @ApiModelProperty(value = "订单状态：1.已完成 2.待支付 3.已关闭 4.已支付")
    @TableField(value = "status")
    private Integer status;

    @ApiModelProperty(value = "是否发货")
    @TableField(value = "is_ship")
    private Integer isShip;

    @ApiModelProperty(value = "是否需要补发货")
    @TableField(value = "is_Reship")
    private Integer isReship;

    @ApiModelProperty(value = "操作类型：1.设备导入 2.版本续订 3.版本续订（含SIM卡续费） 4.版本升级 5.SIM卡续费 ")
    @TableField(value = "operate_type")
    private Integer operateType;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
    
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * ALTER TABLE t_saas_order
     * ADD COLUMN is_sync_customer_expire TINYINT(1) NULL DEFAULT 0
     * COMMENT '续费时是否同步用户到期时间：0-不同步，1-同步';
     */
    @ApiModelProperty(value = "续费时是否同步用户到期时间")
    @TableField(value = "is_sync_customer_expire")
    private Integer isSyncCustomerExpire;

}