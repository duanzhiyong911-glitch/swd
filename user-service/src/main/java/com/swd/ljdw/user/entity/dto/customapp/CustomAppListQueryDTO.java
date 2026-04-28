package com.swd.ljdw.user.entity.dto.customapp;

import com.swd.ljdw.commons.pojo.business.PageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author 20438
 */
@Data
@ApiModel("定制应用列表查询DTO")
public class CustomAppListQueryDTO extends PageDto {

    @ApiModelProperty(value = "客户ID")
    private Long entId;

    @ApiModelProperty(value = "定制范围 1:PC 2:APP 3:PC&APP")
    private Integer customScope;

    @ApiModelProperty(value = "应用名称")
    private String appName;

    @ApiModelProperty(value = "是否包含下级", required = true)
    private Boolean subFlag;
}


