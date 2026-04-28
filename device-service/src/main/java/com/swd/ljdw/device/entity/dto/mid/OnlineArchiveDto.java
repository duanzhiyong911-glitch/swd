package com.swd.ljdw.device.entity.dto.mid;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 */
@Data
public class OnlineArchiveDto {
    @ApiModelProperty(value = "组织id")
    private Long entId;
    @ApiModelProperty(value = "在线数量")
    private Integer onlineCount;
    @ApiModelProperty(value = "创建时间")
    private String createTime;
}
