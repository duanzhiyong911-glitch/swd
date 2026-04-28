package com.swd.ljdw.function.pack.entity.vo.order;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.api.pojo.device.RemoteInvalidInfoResDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zcone
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "支付订单返参")
public class BasePayOrderVO extends BaseSimCardOrderVO {

    @ApiModelProperty("业务订单号")
    private String busTradeNo;

    @ApiModelProperty("订单总费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalAmount;

    @ApiModelProperty("版本名称")
    private String versionName;

    @ApiModelProperty("代理价（单价）")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal agentPrice;

    @ApiModelProperty("成功的订单设备总量")
    private Integer deviceCount;
    
    @ApiModelProperty("无效导入设备信息列表")
    private List<RemoteInvalidInfoResDto> invalidList;
    
    @ApiModelProperty("订单号")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;
    
    @ApiModelProperty(value = "是否终身：1.是 0.否")
    private Integer lifetime;
    
    @ApiModelProperty(value = "备注")
    private String remark;

}
