package com.swd.ljdw.api.pojo.alarm.api;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LSY
 * @since 2025/2/17
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RemoteCarFenceAlarmDetailDto extends TimeRangePageDto {
    @ApiModelProperty(value = "设备imei")
    private String imei;

    @ApiModelProperty(value = "围栏名称")
    private String carFenceName;

    @ApiModelProperty(value = "报警类型")
    private String alarmType;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;
    
    @ApiModelProperty(value = "token,仅用于对外api")
    private String token;
}
