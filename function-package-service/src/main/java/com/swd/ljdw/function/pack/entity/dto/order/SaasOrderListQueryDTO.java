package com.swd.ljdw.function.pack.entity.dto.order;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "订单列表查询入参")
public class SaasOrderListQueryDTO extends TimeRangePageDto {

    @ApiModelProperty(value = "企业id")
    private Long entId;

    @ApiModelProperty(value = "业务订单号")
    private String busTradeNo;

    @ApiModelProperty(value = "操作类型：1.设备导入 2.版本续订 3.版本续订（含SIM卡续费） 4.版本升级 5.SIM卡续费")
    private String operateType;

    @ApiModelProperty(value = "订单状态：1.已完成 2.待支付 3.已关闭 4.已支付")
    private Integer status;

    @ApiModelProperty(value = "流水号")
    private String tradeNo;

    @ApiModelProperty(value = "支付方式：0.免支付 1.微信 2.支付宝 3.stripe 4.平台余额 5.paypal")
    private Integer payType;

}
