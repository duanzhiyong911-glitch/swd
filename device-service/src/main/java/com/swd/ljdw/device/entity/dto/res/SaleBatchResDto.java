package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/6/18
 */
@Data
@ApiModel("批量销售响应实体")
public class SaleBatchResDto {
    @ApiModelProperty("原本已属于指定客户的imei列表")
    private List<String> exist;
    @ApiModelProperty("成功销售的imei列表")
    private List<String> success;
    @ApiModelProperty("用户到期时间晚于平台到期的imei列表")
    private List<String> outServiceTime;
}
