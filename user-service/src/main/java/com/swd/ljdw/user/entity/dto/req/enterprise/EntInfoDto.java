package com.swd.ljdw.user.entity.dto.req.enterprise;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("企业信息请求实体")
public class EntInfoDto {
    @ApiModelProperty("企业id")
    private Long entId;
    @ApiModelProperty("开始时间")
    private String startTime;
    @ApiModelProperty("结束时间")
    private String endTime;
    @ApiModelProperty("企业类型")
    private Integer entType;
    @ApiModelProperty("企业名称")
    private String entName;
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("页码")
    private Long pageIndex = 1L;
    @ApiModelProperty("页大小")
    private Long pageSize = 20L;
    @ApiModelProperty("是否升序， 默认降序")
    private Boolean asc = false;
    @ApiModelProperty("是否包含下级，默认不包含")
    private Boolean subFlag = false;
}
