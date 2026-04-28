package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("亚马逊单号关联管理请求参数")
public class ClientAmazonRelationDto extends TimeRangePageDto {
    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "亚马逊单号id")
    private Long amazonId;
    @ApiModelProperty(value = "carId")
    private Long carId;
    @ApiModelProperty(value = "imei号")
    private String imei;
    @ApiModelProperty(value = "创建时间")
    private String createTime;
    @ApiModelProperty(value = "更新时间")
    private String updateTime;
}
