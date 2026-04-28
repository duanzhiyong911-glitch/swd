package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/4/9
 */
@Data
@ApiModel("校验续订设备imei请求实体")
public class ValidRefillImeiReqDto {
    @ApiModelProperty("批次id")
    private Long batchId;
    @ApiModelProperty(value = "是否终身：1.是 0.否")
    private Integer lifetime;
    @ApiModelProperty(value = "设备信息", required = true)
    private List<String> imeiList;
}
