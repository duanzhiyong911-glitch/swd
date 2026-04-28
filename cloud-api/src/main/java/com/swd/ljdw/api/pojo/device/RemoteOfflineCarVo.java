package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RemoteOfflineCarVo  {
    @ApiModelProperty(value = "token")
    private String token;
    @ApiModelProperty(value = "用户id")
    private Long userId;
    @ApiModelProperty(value = "是否包含下级")
    private Boolean recursion = false;
    /**
     * 数量
     */
    @ApiModelProperty(value = "行数",required = true)
    private Integer rowCount = 20;
    /**
     * 页码
     */
    @ApiModelProperty(value = "页码",required = true)
    private Integer pageNO = 1;
    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    private String startTime;
    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private String endTime;
    /**
     * 偏移量
     */
    @ApiModelProperty(value = "偏移量")
    private Integer offset;
}
