package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotBlank;
import com.swd.ljdw.base.core.annotation.validate.NotEmpty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/12/2
 */
@Data
@ApiModel("批量更新用户到期时间")
public class UpdateCustomExpireTimeBatchReqDto {
    @ApiModelProperty("设备id列表")
    @NotEmpty(message = "carIdList must not be empty", transCode = "30214")
    private List<Long> carIdList;
    @ApiModelProperty("用户到期时间")
    @NotBlank(message = "customExpireTime must not be blank")
    private String customExpireTime;
}
