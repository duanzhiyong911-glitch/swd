package com.swd.ljdw.device.entity.dto.res;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("带宽流量批次详情分页请求")
public class BandwidthBatchDetailDto extends CommonBaseReq {

    @ApiModelProperty(value = "批次号",required = true)
    private Long batchId;

    @ApiModelProperty("IMEI")
    private String imei;

} 