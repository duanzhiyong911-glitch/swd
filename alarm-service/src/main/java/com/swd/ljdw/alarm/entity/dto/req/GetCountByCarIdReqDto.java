package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotBlank;
import com.swd.ljdw.base.core.annotation.validate.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/11/18
 */
@Data
@ApiModel("设备告警数量获取接口请求实体")
public class GetCountByCarIdReqDto {
    @ApiModelProperty(value = "车辆id", required = true)
    @NotNull(message = "carId must not be null")
    private Long carId;

    @ApiModelProperty(value = "开始时间", required = true)
    @NotBlank(message = "startTime must not be blank")
    private String startTime;

    @ApiModelProperty(value = "结束时间", required = true)
    @NotBlank(message = "endTime must not be blank")
    private String endTime;
}
