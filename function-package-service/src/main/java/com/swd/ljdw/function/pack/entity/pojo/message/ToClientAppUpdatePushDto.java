package com.swd.ljdw.function.pack.entity.pojo.message;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-更新推送绑定信息
 * @Author
 * @Since
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientAppUpdatePushDto {

    @ApiModelProperty(value = "客户端id")
    private String clientId;

    @ApiModelProperty(value = "语言")
    private String lang;

}

