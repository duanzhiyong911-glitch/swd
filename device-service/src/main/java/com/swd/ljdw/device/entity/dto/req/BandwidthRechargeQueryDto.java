package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("带宽流量充值添加设备")
public class BandwidthRechargeQueryDto extends CommonBaseReq {

    @ApiModelProperty("IMEI列表")
    private List<String> imeis;

} 