package com.swd.ljdw.user.entity.po;

import com.swd.ljdw.commons.pojo.TokenUser;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "saas用户")
public class SaasUser extends TokenUser {
    @ApiModelProperty("token")
    private String token;
    @ApiModelProperty("谷歌地图状态，0可用，1不可用")
    private String mapStatus;
    @ApiModelProperty("用户来源 saas（saas用户）/customizeUser（定制用户）")
    private String userSource;

}
