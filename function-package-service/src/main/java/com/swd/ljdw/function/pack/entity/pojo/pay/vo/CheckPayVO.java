package com.swd.ljdw.function.pack.entity.pojo.pay.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName CheckPayVO
 * @Author wuyz
 * @Date 2022/12/2 14:25
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CheckPayVO {

    @ApiModelProperty("是否支付")
    private Boolean isPay;
}
