package com.swd.ljdw.location.entity.dto.appToClient.req;

import com.swd.ljdw.api.pojo.location.third.UserDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 里程统计概览入参
 * @Author ZCone
 * @Since 2022/11/19 11:02
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientMileageStaDto {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "用户")
    private TokenUser user;
}
