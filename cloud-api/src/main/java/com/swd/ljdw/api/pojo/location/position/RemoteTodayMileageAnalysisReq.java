package com.swd.ljdw.api.pojo.location.position;

import com.swd.ljdw.api.pojo.location.third.CarDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RemoteTodayMileageAnalysisReq {

    @ApiModelProperty(value = "车辆")
    private CarDto carDto;

    @ApiModelProperty(value = "时区")
    private Integer timeZoneSecond;

}
