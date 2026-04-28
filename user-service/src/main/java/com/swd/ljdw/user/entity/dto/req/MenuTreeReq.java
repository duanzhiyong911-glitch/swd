package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;
import lombok.Data;

import java.util.List;

/**
 * @author xJh
 * @since  2026/1/20
 **/
@Data
@ApiModel("树形菜单请求")
public class MenuTreeReq {

    @ApiModelProperty(value = "语言",required = true,example = "cn")
    private String lang;

    @ApiModelProperty(value = "菜单类型",required = false)
    private List<Integer> menuTypes;

}
