package com.swd.ljdw.function.pack.entity.pojo.simcard;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description sim卡订阅VO
 * @Author ZCone
 * @Since 2023/7/24 14:21
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SimCardSubscribeVO {

    @ApiModelProperty("流水号")
    private String tradeNo;

}
