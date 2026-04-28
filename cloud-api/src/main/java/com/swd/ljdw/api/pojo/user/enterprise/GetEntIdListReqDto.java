package com.swd.ljdw.api.pojo.user.enterprise;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/4
 */
@Data
@ApiModel("获取企业id列表接口请求实体")
public class GetEntIdListReqDto {
    @ApiModelProperty("企业id")
    private Long entId;
    @ApiModelProperty("成员id")
    private Long employeeId;
}
