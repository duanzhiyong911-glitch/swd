package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BindAppleAccountDto {
    @ApiModelProperty("identityToken")
    private String identityToken;
    @ApiModelProperty("userID")
    private String userID;
    @ApiModelProperty("authorizationCode")
    private String authorizationCode;
    @ApiModelProperty("realUserStatus")
    private String realUserStatus;
    @ApiModelProperty("fullName")
    private String fullName;
    @ApiModelProperty("email")
    private String email;
    @ApiModelProperty("语言")
    private String lang;
}
