package com.swd.ljdw.function.pack.entity.pojo.voice;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-下发录音指令 返参实体
 * @Author ldy
 * @Since 2022/11/16 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientVoiceControlVo {


    @ApiModelProperty(value = "流水号")
    private  String serNO;
}
