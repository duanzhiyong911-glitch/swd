package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotEmpty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import java.util.List;

/**
 * @author LSY
 * @since 2024/11/2
 */
@Data
@ApiModel("批量添加偏好设置请求实体")
public class UserPreferenceAddBatchReqDto {
    @Valid
    @ApiModelProperty("用户偏好列表")
    @NotEmpty(message = "userPreferenceList must not be empty")
    private List<UserPreferenceAddReqDto> userPreferenceList;
}
