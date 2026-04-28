package com.swd.ljdw.api.pojo.location.business;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description feign调用-停留详单vo
 * @Author ZCone
 * @Since 2023/4/29 23:17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StopDetailResDto {

    @ApiModelProperty("停留详单")
    private List<StopDetail> stopDetails;

    @ApiModelProperty("数量")
    private Integer count;
}
