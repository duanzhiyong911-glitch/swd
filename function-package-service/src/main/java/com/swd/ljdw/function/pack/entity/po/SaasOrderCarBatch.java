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
@ApiModel(value = "saas-订单车辆批次")
@TableName(value = "t_saas_order_car_batch")
public class SaasOrderCarBatch {

    @ApiModelProperty(value = "主键id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "车辆批次id")
    @TableField(value = "car_batch_id")
    private Long carBatchId;

    @ApiModelProperty(value = "车辆id")
    @TableField(value = "car_id")
    private Long carId;

    @ApiModelProperty(value = "imei号")
    @TableField(value = "imei")
    private String imei;

    @ApiModelProperty(value = "设备名称")
    @TableField(value = "machine_name")
    private String machineName;

    @ApiModelProperty(value = "单台设备价格")
    @TableField(value = "amount")
    private BigDecimal amount;

    @ApiModelProperty(value = "iccid")
    @TableField(value = "iccid")
    private String iccid;

    @ApiModelProperty(value = "单张sim卡续费价格")
    @TableField(value = "iccid_renew_amount")
    private BigDecimal iccidRenewAmount;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}