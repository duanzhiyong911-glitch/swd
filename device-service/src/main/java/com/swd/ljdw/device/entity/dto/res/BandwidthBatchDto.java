package com.swd.ljdw.device.entity.dto.res;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("带宽流量批次分页请求")
public class BandwidthBatchDto extends CommonBaseReq {

    @ApiModelProperty("批次号")
    private Long batchId;

    @ApiModelProperty("类型:1:充值 2:回收")
    private Integer rechargeType;

    @ApiModelProperty("操作账号")
    private String userName;

    @ApiModelProperty("开始时间")
    private String startTime;

    @ApiModelProperty("结束时间")
    private String endTime;

} 