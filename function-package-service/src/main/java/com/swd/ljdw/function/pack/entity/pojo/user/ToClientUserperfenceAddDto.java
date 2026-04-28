package com.swd.ljdw.function.pack.entity.pojo.user;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-添加用户偏好设置 出入参实体
 * @Author ldy
 * @Since 2022/11/21 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientUserperfenceAddDto {



    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "偏好设置字符串")
    private String perfenceString;

    @ApiModelProperty(value = "偏好设置Id")
    private Long perfenceId;

}
