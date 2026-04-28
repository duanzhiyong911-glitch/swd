package com.swd.ljdw.user.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SetPassWrodDto {

    @ApiModelProperty("密码")
    private String password;

}
