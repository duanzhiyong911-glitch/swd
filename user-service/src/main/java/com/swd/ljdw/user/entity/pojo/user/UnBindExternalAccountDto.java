package com.swd.ljdw.user.entity.pojo.user;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UnBindExternalAccountDto {
    @ApiModelProperty("0：微信 1：apple")
    private Integer type;
}
