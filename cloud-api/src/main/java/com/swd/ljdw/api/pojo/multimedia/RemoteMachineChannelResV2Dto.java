package com.swd.ljdw.api.pojo.multimedia;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jetbrains.annotations.NotNull;

/**
 * @author lrk
 */
@Data
public class RemoteMachineChannelResV2Dto implements Comparable<RemoteMachineChannelResV2Dto> {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("功能id")
    private Integer functionId;

    @ApiModelProperty("通道号名称")
    private String channelName;

    @ApiModelProperty("通道号")
    private Integer channelNumber;

    @ApiModelProperty("实时默认是否勾选,1勾选，0不勾选")
    private Integer isChecked;

    @ApiModelProperty("默认是否勾选,1勾选，0不勾选")
    private Integer playBackChecked;

    @Override
    public int compareTo(@NotNull RemoteMachineChannelResV2Dto o) {
        return Integer.compare(getChannelNumber(), o.getChannelNumber());
    }
}
