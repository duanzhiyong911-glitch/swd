package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.api.pojo.general.BaseDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class CarUpgradeListDto extends BaseDto implements Serializable {
    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "id", required = false, dataType = "Long")
    private Long upgradeBatch;
    @ApiModelProperty(value = "操作客户id", required = false, dataType = "Long")
    private Long operateEntId;
    
    @ApiModelProperty(value = "开始时间", required = false, dataType = "String")
    private String startTime;
    
    @ApiModelProperty(value = "结束时间", required = false, dataType = "String")
    private String endTime;
    
    @ApiModelProperty(value = "是否包含下级 1:包含 0:不包含", required = false, dataType = "String", example = "1")
    private Integer include;

    private Integer index;

    private Integer count;


}
