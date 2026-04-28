package com.swd.ljdw.device.entity.pojo.appToClient.car;

import com.swd.ljdw.device.entity.dto.CarDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @Description C端APP-设备服务
 * @Author ZCone
 * @Since 2022/11/21 10:52
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarServiceDto {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "服务状态：1.服务激活（付费） 2.服务未激活（未付费）")
    private Integer serviceStatus;

    @Deprecated
    private Integer serviceType;

    @ApiModelProperty(value = "体验期到期时间")
    private String expTime;

    @ApiModelProperty(value = "创建时间")
    private String createTime;

    @ApiModelProperty(value = "更新时间")
    private String updateTime;

    @ApiModelProperty(value = "车辆")
    private List<CarDto> cars;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty("功能包类型")
    private Integer funcPackType;
    @ApiModelProperty(value = "套餐id")
    private Long funcPackId;

    public ToClientCarServiceDto(List<CarDto> cars) {
        this.cars = cars;
    }
}
