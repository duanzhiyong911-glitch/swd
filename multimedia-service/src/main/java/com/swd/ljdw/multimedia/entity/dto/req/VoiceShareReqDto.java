package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModel;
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
@ApiModel("分享录音请求实体")
public class VoiceShareReqDto {

    @ApiModelProperty(value = "录音地址")
    private List<String> voices;

}
