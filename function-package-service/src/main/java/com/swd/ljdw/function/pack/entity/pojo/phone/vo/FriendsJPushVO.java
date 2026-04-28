package com.swd.ljdw.function.pack.entity.pojo.phone.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "极光推送好友信息",description = "极光推送好友信息")
public class FriendsJPushVO {
    @ApiModelProperty(value = "被邀请人用户类型")
    private Integer userType;
    @ApiModelProperty(value = "被邀请人用户id")
    private Long userId;
    @ApiModelProperty(value = "邀请人名称")
    private String name;
    @ApiModelProperty(value = "邀请人手机号")
    private String phone;
}
