package com.swd.ljdw.function.pack.entity.pojo.message;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-解绑APP推送 入参
 * @Author ldy
 * @Since 2022/11/21 16:01
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientAppPushUnBoundDto {

    @ApiModelProperty(value = "客户端id")
    private String clientId;

}
