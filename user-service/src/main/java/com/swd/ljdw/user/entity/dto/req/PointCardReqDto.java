package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotNull;
import com.swd.ljdw.base.core.annotation.validate.Positive;
import com.swd.ljdw.base.core.annotation.validate.Range;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("点卡请求实体")
public class PointCardReqDto {
    @ApiModelProperty(value = "卡类型（1：普通导入点；2：终身导入点；3：年卡；4：终身卡）", example = "1", required = true)
    @NotNull(message = "pointCardType must not be null")
    @Range(min = 1L, max = 4L, message = "pointCardType must be between {min} and {max}")
    private Integer pointCardType;

    @ApiModelProperty(value = "数量", example = "10", required = true)
    @NotNull(message = "changePointCardCount must not be null")
    @Positive(message = "changePointCardCount must be positive")
    private Integer changePointCardCount;
}
