package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author lrk
 */
@Data
@ApiModel(value = "SupervisorDeviceDeleteDto", description = "监管员设备关联DTO")
public class SupervisorDeviceDeleteDto {

    @ApiModelProperty(value = "设备IMEI号")
    private List<String> imeis;

    @NotNull
    @ApiModelProperty(value = "监管员成员ID")
    private Long supervisorEmpId;

    @ApiModelProperty(value = "是否选中全部")
    private Boolean isAll;
}
