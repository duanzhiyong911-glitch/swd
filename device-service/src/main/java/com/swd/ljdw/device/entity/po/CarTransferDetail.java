package com.swd.ljdw.device.entity.po;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 车辆转移批次详情
 *
 * @author saiuna
 * @date 2021-01-22 20:33:20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("转移记录详情")
public class CarTransferDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("转移id")
    private Long transferId;

    @ApiModelProperty("imei")
    private String imei;

    @ApiModelProperty("设备类型id")
    private Integer machineTypeId;

    @ApiModelProperty("设备类型名称")
    private String machineTypeName;

    @ApiModelProperty("设备名称")
    private String machineName;
    /**
     * 原归属用户编号
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("原客户id")
    private Long originEntId;

    @ApiModelProperty("原客户名称")
    private String originEntName;

    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("原客户账号id")
    private Long originAdminId;

    @ApiModelProperty("原客户账号名称")
    private String originAdminName;
}
