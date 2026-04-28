package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotEmpty;
import com.swd.ljdw.base.core.annotation.validate.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import java.util.List;

/**
 * @author LSY
 * @since 2024/11/27
 */
@Data
@ApiModel("变更点卡请求实体")
public class ChangePointCardReqDto {
    @Valid
    @ApiModelProperty(value = "点卡列表", required = true)
    @NotEmpty(message = "pointCardList must not be empty")
    private List<PointCardReqDto> pointCardList;
    @ApiModelProperty(value = "目标客户id", required = true)
    @NotNull(message = "targetEntId must not be null")
    private Long targetEntId;
    @ApiModelProperty("备注")
    private String remark;
}
