package com.swd.ljdw.device.entity.dto.res;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("带宽流量统计分页请求")
public class BandwidthStatDto extends CommonBaseReq {

    @ApiModelProperty("关键词（设备名称、IMEI号、车牌号）")
    private String keyword;

    @ApiModelProperty("客户ID")
    private Long targetUserId;

    @ApiModelProperty("类型,以逗号分隔：1-正常 2-带宽流量预警 3-带宽流量耗尽")
    private String dataStatus;

    @ApiModelProperty("型号")
    private String machineType;

    @ApiModelProperty("统计时间，格式：yyyy-MM")
    private String statMonth;

    @ApiModelProperty("是否包含下级")
    private Boolean subFlag = false;

} 