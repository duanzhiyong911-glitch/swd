package com.swd.ljdw.location.entity.dto.appToClient.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description
 * @Author ldy
 * @Since 2022/11/24 20:25
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarMileageStaMoreVo {

    @ApiModelProperty(value = "下标")
    private Integer index;

    @ApiModelProperty(value = "开始时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String startTime;

    @ApiModelProperty(value = "结束时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String endTime;

    @ApiModelProperty(value = "driveMeter")
    private Long driveMeter;

    @ApiModelProperty(value = "driveSecond")
    private Long driveSecond;

    @ApiModelProperty(value = "driveCount")
    private Integer driveCount;
}
