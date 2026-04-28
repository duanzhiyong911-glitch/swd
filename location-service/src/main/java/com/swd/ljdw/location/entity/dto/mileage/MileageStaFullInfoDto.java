package com.swd.ljdw.location.entity.dto.mileage;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author lrk
 * @date 2025/9/17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MileageStaFullInfoDto {

    public static final MileageStaFullInfoDto EMPTY = new MileageStaFullInfoDto();

    /**
     * 按日统计的里程信息
     */
    @ApiModelProperty(value = "按日统计的里程信息")
    List<MileageDayStaBaseInfoDto> dayStaBaseInfos;

    /**
     * 运动时长
     */
    @ApiModelProperty(value = "运动时长")
    private Long sportTime;

}
