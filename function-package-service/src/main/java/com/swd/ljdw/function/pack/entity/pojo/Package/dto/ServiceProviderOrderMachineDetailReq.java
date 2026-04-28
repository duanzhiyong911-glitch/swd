package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 服务商订单查询设备详情
 * @author zhangqin
 */
@Data
@AllArgsConstructor
@NoArgsConstructor

public class ServiceProviderOrderMachineDetailReq extends CommonBaseReq {

    @ApiModelProperty(value = "服务商订单号主键id", required = true)
    private String id;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "设备类型")
    private String machineType;

    @ApiModelProperty(value = "设备名称")
    private String machineName;
}
