package com.swd.ljdw.general.feign.forest.helpCenter.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author xJh
 * @since  2026/1/20
 **/
@Data
@ApiModel("添加用户已读记录")
public class UserReadRecordReq {

    @ApiModelProperty(value = "文章ID", required = true, example = "10001")
    private Integer articleId;

    @ApiModelProperty(value = "用户id", required = false)
    private String userId;


}
