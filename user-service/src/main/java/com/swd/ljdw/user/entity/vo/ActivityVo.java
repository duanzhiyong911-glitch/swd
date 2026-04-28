package com.swd.ljdw.user.entity.vo;

import com.swd.ljdw.user.entity.pojo.Activity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("活动公告入参")
public class ActivityVo {
    @ApiModelProperty(value = "活动对象")
    private Activity activity;

    @ApiModelProperty(value = "用户编号")
    private List<Long> userIds;

}
