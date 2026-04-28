package com.swd.ljdw.function.pack.entity.pojo.car;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "ClientImeiImportRecordQueryDTO", description = "导入记录详情查询DTO")
public class ClientImeiImportRecordQueryDTO extends CommonBaseReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "设备型号")
    private String machineTypeName;

    @ApiModelProperty(value = "设备型号", hidden = true)
    private Integer machineType;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "设备号（imei）")
    private String imei;

    @ApiModelProperty(value = "批次号", required = true)
    private String batchNum;
}
