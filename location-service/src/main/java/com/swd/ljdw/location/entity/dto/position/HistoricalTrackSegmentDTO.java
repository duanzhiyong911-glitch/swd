package com.swd.ljdw.location.entity.dto.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xJh
 * @date 2025/4/11
 * 有历史轨迹的区间
 **/
@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class HistoricalTrackSegmentDTO {

    /**
     * 有历史轨迹的日期 - yyyy-MM-dd
     */
    @ApiModelProperty("有历史轨迹的日期 - yyyy-MM-dd")
    private String dayTime;

    /**
     * 当天的日程数
     */
    @ApiModelProperty("当天的日程数")
    private Integer dayMileage;

}
