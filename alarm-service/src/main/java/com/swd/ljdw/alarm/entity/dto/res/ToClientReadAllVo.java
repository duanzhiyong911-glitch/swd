package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-告警消息全部更新已读 返参
 * @Author ldy
 * @Since 2022/11/24 19:01
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientReadAllVo {



    @ApiModelProperty(value = "成功1  失败0")
    private Integer result;
}
