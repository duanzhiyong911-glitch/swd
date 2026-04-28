package com.swd.ljdw.general.entity.dto.mq.push;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TestPushDTO extends PushDTO {
    /**
     * 消息标题
     */
    @ApiModelProperty("消息标题")
    private String title;
    /**
     * 消息内容
     */
    @ApiModelProperty("消息内容")
    private String body;

    /**
     * 设备ID
     */
    @ApiModelProperty("设备ID")
    private String clientId;

    /**
     * client1,client2...
     */
    @ApiModelProperty("client1表示B端推送,client7表示C端推送")
    private String configName;
}
