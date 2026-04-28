package com.swd.ljdw.device.entity.dto.req;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lrk
 */
@Data
@ApiModel(value = "SupervisorDeviceAddDto", description = "监管员设备关联DTO")
public class SupervisorDeviceAddDto {

    /**
     * 设备IMEI号
     * 用于唯一标识一个设备
     */
    @NotEmpty
    @ApiModelProperty(value = "imeis")
    private List<String> imeis;

    /**
     * 监管员成员ID
     */
    @NotNull
    @ApiModelProperty(value = "虚拟账号ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long supervisorEmpId;
}
