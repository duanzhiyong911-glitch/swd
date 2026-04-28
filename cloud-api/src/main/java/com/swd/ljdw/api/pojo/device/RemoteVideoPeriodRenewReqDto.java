package com.swd.ljdw.api.pojo.device;

import com.swd.ljdw.api.pojo.device.api.CarDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @author 20438
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteVideoPeriodRenewReqDto {
    @ApiModelProperty("设备列表")
    private List<CarDto> carDtoList;

    @ApiModelProperty(value = "是否终身：1.是 0.否")
    private Integer lifetime;
}
