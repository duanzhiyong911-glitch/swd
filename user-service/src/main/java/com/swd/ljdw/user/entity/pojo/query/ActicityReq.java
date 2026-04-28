package com.swd.ljdw.user.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * 公告
 * @author: saiuna
 * @Date: 2020/12/18  15:33
 */
@Data
@ToString
@ApiModel("活动公告请求")
public class ActicityReq extends CommonBaseReq {


    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "是否展示 ： 0 不展示， 1展示")
    private Boolean showStatu;

    @ApiModelProperty(value = "语言")
    private String lang;

    @ApiModelProperty(value = "活动id")
    private Long activityId;


}