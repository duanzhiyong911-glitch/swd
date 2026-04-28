package com.swd.ljdw.commons.pojo.business;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("带时间范围分页请求参数")
public class TimeRangePageDto extends PageDto{

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;
    
    private String parentLink;

    public TimeRangePageDto() {
    }

    public TimeRangePageDto(Integer pageSize, Integer pageIndex) {
        super(pageSize, pageIndex);
    }
}
