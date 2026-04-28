package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 监管员设备总览
 *
 * @author lrk
 * @date 2025/6/19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorDeviceOverviewDto {

    @ApiModelProperty("监管员成员ID")
    private String supervisorEmpId;

    @ApiModelProperty("监管员名称")
    private String supervisorNickName;

    @ApiModelProperty("监管员账号")
    private String supervisorUserName;

    @ApiModelProperty("设备数量")
    private Integer deviceCount;

}
