package com.swd.ljdw.function.pack.entity.pojo.phone.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 */
@Data
public class ToClientUserInfoVo {
    @ApiModelProperty(value = "用户id,雪花id")
    private Long userId;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户姓名")
    private String userName;

    @ApiModelProperty(value = "用户显示名称")
    private String name;

    @ApiModelProperty(value = "联系人")
    private String linkMan;

    @ApiModelProperty(value = "联系电话")
    private String linkPhone;

    @ApiModelProperty(value = "头像地址")
    private String imageURL;
}
