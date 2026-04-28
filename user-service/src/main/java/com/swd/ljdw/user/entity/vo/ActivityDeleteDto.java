package com.swd.ljdw.user.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel("活动公告删除入参")
public class ActivityDeleteDto {

    @ApiModelProperty(value = "公告id")
    private String activityIds;

}
