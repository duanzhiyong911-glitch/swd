package com.swd.ljdw.user.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("活动公告读取信息请求参数")
public class ReadReq extends CommonBaseReq {

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "机器名")
    private String machineName;

    @ApiModelProperty(value = "是否已读 ： 0 未读， 1 已读")
    private Boolean readFlag;

    @ApiModelProperty(value = "语言")
    private String lang;


}
