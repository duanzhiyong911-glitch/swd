package com.swd.ljdw.device.entity.dto.res;

import com.swd.ljdw.device.entity.SupervisorDeviceRelation;
import com.swd.ljdw.device.entity.dto.CarDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/6/19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorDeviceDto {

    @ApiModelProperty("监管员成员ID")
    private String supervisorEmpId;

    @ApiModelProperty("IMEI")
    private String imei;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("设备型号")
    private Integer machineType;

    public static SupervisorDeviceDto convert(CarDto carDto) {
        return SupervisorDeviceDto.builder()
                .imei(carDto.getImei())
                .machineName(carDto.getMachineName())
                .machineType(carDto.getMachineType())
                .build();
    }

}
