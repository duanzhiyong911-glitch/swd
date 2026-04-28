package com.swd.ljdw.function.pack.entity.vo.order;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel("sim卡订单返参")
public class BaseSimCardOrderVO {

    @ApiModelProperty("sim卡续费时长，现在写死默认1年")
    private Integer simCardRenewDuration;

}
