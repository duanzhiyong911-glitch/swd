package com.swd.ljdw.function.pack.entity.dto.order;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "支付订单入参")
public class BasePayOrderDTO extends BaseSimCardOrderDTO {

    @ApiModelProperty(value = "版本id", required = false)
    private Long versionId;

    @ApiModelProperty(value = "版本周期id", required = false)
    private Long periodId;

    @ApiModelProperty(value = "是否终身：1.是 0.否")
    private Integer lifetime;

    @ApiModelProperty(value = "代理配置id", required = false)
    private Long agentConfigId;

    @ApiModelProperty(value = "操作类型：1.设备导入 2.版本续订 3.版本续订（含SIM卡续费）4.版本升级 5.SIM卡续费", required = true)
    private Integer operateType;

    @ApiModelProperty(value = "支付金额", required = false)
    private String amount;

    @ApiModelProperty(value = "车辆批次id", required = false)
    private Long carBatchId;

    @ApiModelProperty(value = "是否同时续费SIM卡：1.是 0.否", required = false)
    private Integer renewSimCard;

    @ApiModelProperty(value = "支付类型：0.免支付 1.微信 2.支付宝 3.stripe支付 4.平台账户余额支付 5,paypal支付 6，点卡支付", required = true)
    private Integer payType;
    
    @ApiModelProperty(value = "批次id")
    private Long batchId;
    
    @ApiModelProperty(value = "设备型号id", required = false)
    private Integer machineTypeId;
    
    @ApiModelProperty(value = "目标id", required = false)
    private Long entId;
    
    @ApiModelProperty(value = "设备信息", required = true)
    private List<String> imeiList;

    @ApiModelProperty(value = "SIM卡信息", required = true)
    private List<BaseSimCardOrderDTO> cardOrders;

    @ApiModelProperty(value = "备注", required = false)
    private String remark;

}
