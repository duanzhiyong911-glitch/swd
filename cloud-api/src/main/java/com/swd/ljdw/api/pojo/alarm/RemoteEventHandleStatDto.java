package com.swd.ljdw.api.pojo.alarm;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("事件处理统计数据")
public class RemoteEventHandleStatDto {
    
    @ApiModelProperty("未处理数量")
    private Integer noHandleCount;
    
    @ApiModelProperty("处理中数量")
    private Integer inHandleCount;
    
    @ApiModelProperty("本月发生数量")
    private Integer monthCount;
    
    @ApiModelProperty("本月已解决数量")
    private Integer monthResolvedCount;

} 