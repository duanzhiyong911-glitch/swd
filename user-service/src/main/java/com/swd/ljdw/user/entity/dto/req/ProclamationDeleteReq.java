package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value="公告删除入参", description="公告删除入参")
public class ProclamationDeleteReq {

    @ApiModelProperty(value = "系统公告ids，字符串按','切割")
    private String proclamatIds;

}
