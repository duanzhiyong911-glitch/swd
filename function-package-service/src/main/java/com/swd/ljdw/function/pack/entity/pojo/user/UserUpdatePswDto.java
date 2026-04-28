package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdatePswDto {


    @ApiModelProperty(value = "旧密码")
   private String oldPassword;

    @ApiModelProperty(value = "新密码")
   private String newPassword;
}
