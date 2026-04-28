package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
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
