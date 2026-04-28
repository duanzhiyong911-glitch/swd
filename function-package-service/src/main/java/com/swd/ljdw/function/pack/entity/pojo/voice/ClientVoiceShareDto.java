package com.swd.ljdw.function.pack.entity.pojo.voice;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientVoiceShareDto  {

    @ApiModelProperty(value = "录音")
    private List<String> voices;


}
