package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/4/24
 */
@Data
@ApiModel("服务版本车辆统计实体")
public class GetCarVersionStatisticsResDto {
    // 基本版的设备数量、标准版设备数量、标准版已过期设备数量；
    @ApiModelProperty("基本版的设备数量")
    private Long basicVersionCarNum;
    @ApiModelProperty("标准版设备数量")
    private Long standardVersionNum;
    @ApiModelProperty("标准版已过期设备数量")
    private Long standardVersionExpired;

    @ApiModelProperty("标准版7天内到期设备数量")
    private Long standardVersion7DayExpired;

    @ApiModelProperty("标准版30天内到期设备数量")
    private Long standardVersion30DayExpired;
}
