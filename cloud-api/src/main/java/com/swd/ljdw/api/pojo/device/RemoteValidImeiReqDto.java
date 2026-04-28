package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description RemoteValidImeiReqDto
 * @Author wangyi
 * @Date 2024-11-27
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteValidImeiReqDto {
    @ApiModelProperty("批次id")
    private Long batchId;
    @ApiModelProperty("设备型号id")
    private Integer machineTypeId;
    @ApiModelProperty("目标id")
    private Long entId;
    @ApiModelProperty(value = "版本id")
    private Long versionId;
    @ApiModelProperty(value = "是否终身：1.是 0.否")
    private Integer lifetime;
    @ApiModelProperty(value = "设备信息", required = true)
    private List<String> imeiList;
    @ApiModelProperty(value = "SIM卡信息", required = true)
    private List<RemoteBaseSimCardOrderDTO> cardOrders;
    @ApiModelProperty(value = "操作类型：1.设备导入 2.版本续订 3.版本续订（含SIM卡续费）4.版本升级 5.SIM卡续费", required = true)
    private Integer operateType;
}
