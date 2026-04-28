package com.swd.ljdw.user.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/11/26
 */
@Data
@ApiModel("点卡统计响应实体")
@NoArgsConstructor
@AllArgsConstructor
public class PointCardStatisticsResDto {
    @ApiModelProperty("统计日期")
    private String statisticsDate;
    @ApiModelProperty("收入数量")
    private Integer incomeCount;
    @ApiModelProperty("支出数量")
    private Integer spendingCount;
}
