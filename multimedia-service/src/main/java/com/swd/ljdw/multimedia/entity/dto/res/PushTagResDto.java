package com.swd.ljdw.multimedia.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PushTagResDto {


    @ApiModelProperty("播放中的流服务，0实时视频，1回放视频，2双向对讲，没有则返回空字符串")
    private String pushTag;

}
