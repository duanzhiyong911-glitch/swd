package com.swd.ljdw.api.pojo.multimedia;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author lrk
 * @date 2025/4/28
 */
@Data
public class RemoteVideoDataUsageQueryReq {

    @ApiModelProperty("设备ID")
    private List<Long> carIds;

}
