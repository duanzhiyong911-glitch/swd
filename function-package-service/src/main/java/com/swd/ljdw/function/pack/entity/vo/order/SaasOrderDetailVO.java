package com.swd.ljdw.function.pack.entity.vo.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel("订单详情返参")
public class SaasOrderDetailVO {

    @ApiModelProperty("订单id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;

    @ApiModelProperty("业务订单号")
    private String busTradeNo;

    @ApiModelProperty("订单关联批次id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carBatchId;

    @ApiModelProperty("支付者名称")
    private String payUserName;

    @ApiModelProperty("支付者所属企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payParentId;

    @ApiModelProperty("支付者所属企业名称")
    private String payParentName;

    @ApiModelProperty("操作类型：1.设备导入 2.版本续订 3.版本续订（含SIM卡续费） 4.版本升级 5.SIM卡续费")
    private Integer operateType;

    @ApiModelProperty("订单金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal orderAmount;

    @ApiModelProperty("订单状态：1.已完成 2.待支付 3.已关闭 4.已支付")
    private Integer orderStatus;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty("支付id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payId;

    @ApiModelProperty("支付类型：0.免支付 1.微信 2.支付宝 3.stripe 4.账户余额 5.paypal")
    private Integer payType;

    @ApiModelProperty("流水号")
    private String tradeNo;

    @ApiModelProperty("支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String payTime;

    @ApiModelProperty("版本id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long versionId;

    @ApiModelProperty("版本名称")
    private String versionName;

    @ApiModelProperty(value = "周期id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long periodId;

    @ApiModelProperty(value = "是否终身：1.是 0.否")
    private Integer lifetime;

    @ApiModelProperty(value = "版本开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @ApiModelProperty(value = "版本结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    @ApiModelProperty("订单关联车辆批次详情")
    private List<SaasOrderDetailCarBatchVO> carBatchVOList;
    
    @ApiModelProperty(value = "备注")
    private String remark;

}
