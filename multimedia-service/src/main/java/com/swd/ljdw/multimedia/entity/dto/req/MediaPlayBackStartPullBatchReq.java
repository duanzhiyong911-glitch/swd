package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 播放器拿地址请求类
 *
 * @author lrk
 */
@Data
public class MediaPlayBackStartPullBatchReq {

    @ApiModelProperty(value = "批量列表")
    private List<MediaPlayBackStartPullReqVO> devices;

}
