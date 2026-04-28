package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 修改C端用户信息入参
 * @Author ZCone
 * @Since 2023/1/14 11:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientUserUpdateDto {

    @ApiModelProperty(value = "用户显示名称")
    private String name;

    @ApiModelProperty(value = "邮箱")
    private String email;

}
