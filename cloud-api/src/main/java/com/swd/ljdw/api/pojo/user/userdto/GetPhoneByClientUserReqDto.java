package com.swd.ljdw.api.pojo.user.userdto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/6
 */
@Data
@ApiModel("根据C端用户id获取联系号码接口请求实体")
public class GetPhoneByClientUserReqDto {
    @ApiModelProperty("C端用户id列表")
    private List<Long> userIdList;
}
