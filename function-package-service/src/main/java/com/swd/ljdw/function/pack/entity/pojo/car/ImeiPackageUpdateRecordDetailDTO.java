package com.swd.ljdw.function.pack.entity.pojo.car;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 赠送记录详情查询DTO
 * @author zhangqin
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImeiPackageUpdateRecordDetailDTO extends CommonBaseReq {

    @ApiModelProperty(value = "服务商订单号id")
    private String giveOrderId;

    @ApiModelProperty(value = "批次号")
    private String batchNum;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "设备类型")
    private String machineType;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

}
