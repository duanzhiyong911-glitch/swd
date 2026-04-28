package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class MergeVoiceTaskListDto {
    @ApiModelProperty("任务状态， 0： 待执行， 1： 执行中， 2： 执行失败， 3：执行成功，4：已取消")
    private Integer state;
    @ApiModelProperty("开始时间")
    private Date startTime;
    @ApiModelProperty("结束时间")
    private Date endTime;
    @ApiModelProperty("页大小")
    private Integer pageSize;
    @ApiModelProperty("当前页")
    private Integer pageIndex;
}
