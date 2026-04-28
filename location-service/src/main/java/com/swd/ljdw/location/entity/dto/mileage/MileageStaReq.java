package com.swd.ljdw.location.entity.dto.mileage;

import com.swd.ljdw.api.pojo.general.BaseDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MileageStaReq extends BaseDto {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "设备IMEI号")
    private String imei;

    @ApiModelProperty(value = "目标用户id")
    private Long targetUserId;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "所属客户名")
    private String userName;

    /**开始时间*/
    @ApiModelProperty(value = "开始时间")
    private String startTime;

    /**结束时间*/
    @ApiModelProperty(value = "结束时间")
    private String endTime;


}
