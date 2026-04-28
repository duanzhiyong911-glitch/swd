package com.swd.ljdw.api.pojo.device.api;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * @author LSY
 * @since 2024/3/11
 */
@Data
@ApiModel("转移设备查询请求实体")
@NoArgsConstructor
@AllArgsConstructor
public class TransferBatchReqDto {
    @ApiModelProperty("企业id")
    private Long entId;
    @ApiModelProperty("imei列表")
    private Set<String> imeiList;
}
