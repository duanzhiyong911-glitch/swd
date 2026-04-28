package com.swd.ljdw.function.pack.entity.pojo.voice;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientOrderLogVo {

    @ApiModelProperty(value = "录音指令状态：0.关闭 1.智能（声控）录音中 2.自动（持续）录音中 3.手动录音中 6.智能（声控）录音请求中 7.自动（持续）录音请求中 8.手动录音请求中")
    private Integer vioceState;

}
