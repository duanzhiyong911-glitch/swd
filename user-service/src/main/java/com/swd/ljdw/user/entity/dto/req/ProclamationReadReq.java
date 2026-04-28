package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value="公告全部已读入参", description="公告全部已读入参")
public class ProclamationReadReq {

    @ApiModelProperty(value = "系统公告id，字符串按'，'切割")
    private String proclamatIds;

    @ApiModelProperty(value = "平台：1:PC 2:APP 3:PC&APP")
    private Integer platform;

}
