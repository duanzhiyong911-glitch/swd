package com.swd.ljdw.function.pack.entity.pojo.car;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/14 17:38
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarDto {

    @ApiModelProperty(value = "车辆id", required = true)
    private Long carId;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "车辆类型")
    private Integer carType;

    @ApiModelProperty(value = "车牌号")
    private String carNO;

    @ApiModelProperty(value = "sim卡号")
    private String simNO;

    @ApiModelProperty(value = "总里程")
    private Integer mileage;

}
