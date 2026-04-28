package com.swd.ljdw.user.entity.dto.req.enterprise;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("修改密码请求实体")
public class EntUpdatePwDto {
    @ApiModelProperty(value = "企业id")
    private Long entId;
    @ApiModelProperty("更新密码, MD5编码后的")
    private String updatePassword;
}
