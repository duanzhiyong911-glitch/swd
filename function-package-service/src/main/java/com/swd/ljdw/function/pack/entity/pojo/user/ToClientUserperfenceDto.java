package com.swd.ljdw.function.pack.entity.pojo.user;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-查询用户偏好设置 入参实体
 * @Author ldy
 * @Since 2022/11/21 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientUserperfenceDto {


    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "用户名")
    private Long perfenceId;


}
