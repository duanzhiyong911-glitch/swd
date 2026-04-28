package com.swd.ljdw.function.pack.entity.pojo.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PhoneBindStatusVO {
    @ApiModelProperty(value = "手机号是否已被绑定 0：否 1：是（v1.7）")
    private Integer checkExist;

    @JsonIgnore
    @ApiModelProperty(value = "手机号是否注册 0：否 1：是（v1.7）", hidden = true)
    private Integer registerVerify;
}
