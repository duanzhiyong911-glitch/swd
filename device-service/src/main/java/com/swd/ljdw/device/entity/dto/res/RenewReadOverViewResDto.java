package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/4/30
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("续费概览实体")
public class RenewReadOverViewResDto {
    @ApiModelProperty("未读数量")
    private Integer unReadCount;
    @ApiModelProperty("总数量")
    private Integer allCount;
    @ApiModelProperty("更新时间")
    private String time;
}
