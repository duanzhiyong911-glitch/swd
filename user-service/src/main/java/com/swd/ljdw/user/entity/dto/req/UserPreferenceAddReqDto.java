package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotBlank;
import com.swd.ljdw.base.core.annotation.validate.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/11/2
 */
@Data
@ApiModel("添加偏好设置请求实体")
public class UserPreferenceAddReqDto {
    @ApiModelProperty(value = "归属id")
    private Long fkId;

    @ApiModelProperty(hidden = true)
    private Integer fkIdType;

    @ApiModelProperty(value = "用户名", required = true)
    @NotBlank(message = "userName must not be blank")
    private String userName;

    @ApiModelProperty(value = "偏好设置字符串", required = true)
    @NotBlank(message = "perfenceString must not be blank")
    private String perfenceString;

    @ApiModelProperty(value = "偏好设置Id", required = true)
    @NotNull(message = "perfenceId must not be null")
    private Long perfenceId;
}
