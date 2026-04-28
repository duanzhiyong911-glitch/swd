package com.swd.ljdw.multimedia.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("未解决事件信息")
public class UnsolvedAlarmVo {
    @ApiModelProperty("事件id")
    private String alarmId;
    
    @ApiModelProperty("事件类型")
    private Integer alarmType;
    
    @ApiModelProperty("风险等级")
    private Integer riskLevel;
    
    @ApiModelProperty("图片URL")
    private List<String> imageUrls;
    
    @ApiModelProperty("发生时间")
    private String alarmTime;
    
    @ApiModelProperty("处理中时间")
    private String handleTime;
} 