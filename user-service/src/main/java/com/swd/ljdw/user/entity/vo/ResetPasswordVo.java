package com.swd.ljdw.user.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description ResetPasswordVo
 * @Author wangyi
 * @Date 2025-01-15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordVo {
    @ApiModelProperty(value = "用户名")
    private String userName;
    
    @ApiModelProperty(value = "密码")
    private String password;
}
