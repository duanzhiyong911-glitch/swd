package com.swd.ljdw.user.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel("活动公告发布入参")
public class ActivityPublishDto {

    @ApiModelProperty(value = "公告id")
    private Long activityId;

}
