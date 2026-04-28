package com.swd.ljdw.function.pack.entity.pojo.voice;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description C端APP-获取存在录音的时间 返参实体
 * @Author ldy
 * @Since 2022/11/16 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientVoiceExistVo {

    @ApiModelProperty(value = "存在录音文件的日期 格式：yyyy-MM-dd")
    private String dayTime;

    @ApiModelProperty(value = "当天第一条录音id")
    private String voiceId;

}
