package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarsByEntIdPageReqDto {
    @ApiModelProperty("组织id")
    private Long entId;

    @ApiModelProperty("车辆分组id")
    private Long carGroupId;

    @ApiModelProperty("页数")
    private Integer pageIndex;

    @ApiModelProperty("页数大小")
    private Integer pageSize;

    @ApiModelProperty("是否激活")
    private Boolean active;

    @ApiModelProperty("版本Id")
    private List<Long> versionIds;
}
