package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel("活动公告用户入参")
public class ActivityUserReq {

    @ApiModelProperty(value = "活动公告id，字符串用','分割")
    private String activityIds;

}
