package com.swd.ljdw.user.entity.dto.req.enterprise;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("企业信息请求实体")
public class EntDetailInfoDto {
    @ApiModelProperty(value = "企业id",required = true)
    private Long entId;
    @ApiModelProperty(value = "页码",required = false)
    private Long pageNo;
    @ApiModelProperty(value = "页大小",required = false)
    private Long pageSize;
}
