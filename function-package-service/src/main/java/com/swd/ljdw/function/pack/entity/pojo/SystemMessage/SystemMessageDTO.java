package com.swd.ljdw.function.pack.entity.pojo.SystemMessage;

import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SystemMessageDTO{

    @ApiModelProperty("开始时间（UTC）")
    private String startTime;
    @ApiModelProperty("结束时间（UTC）")
    private String endTime;
    @ApiModelProperty("主键id 需要传，首次为0  不传默认为0")
    private Long messageId;
    @ApiModelProperty("查询条件，可以是设备名称（machineName）或者imei号（imei）")
    private String search;
    @ApiModelProperty("页大小 需要传，默认为20")
    private Integer pageSize = 20;
    private ToClientUser toClientUser;
}
