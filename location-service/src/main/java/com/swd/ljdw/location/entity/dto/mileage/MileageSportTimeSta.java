package com.swd.ljdw.location.entity.dto.mileage;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * @author lrk
 * @date 2025/9/17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MileageSportTimeSta {

    public static final MileageSportTimeSta EMPTY = new MileageSportTimeSta(0, 0L);

    /**
     * 里程总和
     */
    @ApiModelProperty(value = "里程总和(米)")
    private Integer mileage;

    /**
     * 运动时长
     */
    @ApiModelProperty(value = "运动时长")
    private Long sportTime;

}
