package com.swd.ljdw.api.pojo.device;

import com.swd.ljdw.commons.pojo.TokenUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/26 15:34
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteGetByTokenReqDto {

    @ApiModelProperty(value = "是否包含下级")
    private Boolean includeSubFlag;
    @ApiModelProperty(value = "user")
    private TokenUser user;

}
