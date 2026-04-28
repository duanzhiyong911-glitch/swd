package com.swd.ljdw.general.feign.forest.helpCenter.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 标题列表响应
 *
 * @author xJh
 * @since 2026/1/15
 */
@ApiModel(description = "标题列表响应")
@Data
public class TitleListResp {

    @ApiModelProperty(value = "标题名称", example = "设备管理")
    private String title;

    @ApiModelProperty(value = "标题ID", example = "100")
    private Integer titleId;

}
