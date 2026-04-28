package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/28 20:04
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarsByUserReqDto {

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "组织id")
    private Long entId;

    @ApiModelProperty(value = "是否包含下级")
    private Boolean subFlag;

    @ApiModelProperty(value = "是否激活")
    private Boolean active;

    @ApiModelProperty("页数")
    private Integer pageIndex;

    @ApiModelProperty("页数大小")
    private Integer pageSize;


    private List<Long> versionIds;

}
