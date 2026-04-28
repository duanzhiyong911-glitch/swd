package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotBlank;
import com.swd.ljdw.base.core.annotation.validate.NotNull;
import com.swd.ljdw.base.core.annotation.validate.Range;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/11/29
 */
@Data
@ApiModel("点卡统计请求实体")
public class PointCardStatisticsReqDto {
    @ApiModelProperty(value = "日志记录归属客户id")
    private Long belongEntId;

    @ApiModelProperty("操作类型")
    @Range(min = 1L, max = 4L, message = "operaType must be between {min} and {max}")
    private Integer operaType;

    @ApiModelProperty("收支类型")
    @Range(min = 0L, max = 1L, message = "type must be between {min} and {max}")
    private Integer type;

    @ApiModelProperty(value = "点卡类型")
    @NotNull(message = "pointCardType must not be null")
    @Range(min = 1L, max = 4L, message = "pointCardType must be between {min} and {max}")
    private Integer pointCardType;

    @ApiModelProperty(value = "开始时间")
    @NotBlank(message = "startTime must not be blank")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    @NotBlank(message = "endTime must not be blank")
    private String endTime;
}
