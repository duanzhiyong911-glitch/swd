package com.swd.ljdw.api.pojo.device;

import com.swd.ljdw.api.pojo.location.third.CarDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 15:10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteListCarDtoByMachineTypeResDto {

    @ApiModelProperty(value = "car集合")
    private List<CarDto> carDtoList;

}
