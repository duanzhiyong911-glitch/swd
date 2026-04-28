package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotBlank;
import com.swd.ljdw.commons.pojo.business.PageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ExpireMsgReqDto extends PageDto {
    @ApiModelProperty("详细id")
    @NotBlank(message = "detailId must not be blank")
    private String detailId;
}
