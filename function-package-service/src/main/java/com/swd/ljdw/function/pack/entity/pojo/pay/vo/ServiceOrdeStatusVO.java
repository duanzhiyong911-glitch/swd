package com.swd.ljdw.function.pack.entity.pojo.pay.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ServiceOrdeStatusVO {

    @ApiModelProperty(value = "支付状态：0.未支付 1.已支付 2.待支付 3.支付失败")
    private Integer payStatus;

}
