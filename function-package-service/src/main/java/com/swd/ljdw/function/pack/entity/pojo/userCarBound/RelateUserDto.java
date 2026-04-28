package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName RelateUserDto
 * @Author wuyz
 * @Date 2023/5/17 11:34
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RelateUserDto {

    @ApiModelProperty(value = "C端用户id")
    private Long userId;

    @ApiModelProperty(value = "密码")
    private String password;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "是否是新注册用户")
    private Boolean flag;

    @ApiModelProperty(value = "昵称")
    private String nickName;
}
