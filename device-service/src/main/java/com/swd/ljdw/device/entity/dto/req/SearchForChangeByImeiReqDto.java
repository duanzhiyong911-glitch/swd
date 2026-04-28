package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/**
 * @author LSY
 * @since 2024/3/7
 */
@Data
@ApiModel("销售-转移设备查询请求实体")
public class SearchForChangeByImeiReqDto {
    @ApiModelProperty("imei列表")
    private Set<String> imeiList;
}
