package com.swd.ljdw.function.pack.entity.pojo.pay.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanzu
 * @description 服务商赠送额度
 * @create 2023-09-07 19:57
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GiftInfoVO {

    @ApiModelProperty("设备总数")
    private Integer totalDevice;

    @ApiModelProperty("赠送总数")
    private Integer totalGiftCount;

    @ApiModelProperty("剩余赠送数")
    private Integer remainGiftCount;

    @ApiModelProperty("比例")
    private Integer proportion;
}
