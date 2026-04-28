package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.api.pojo.device.RemoteBaseSimCardOrderDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/12
 */
@Data
@ApiModel("校验导入设备imei请求实体")
public class ValidImportImeiReqInfo {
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
}
