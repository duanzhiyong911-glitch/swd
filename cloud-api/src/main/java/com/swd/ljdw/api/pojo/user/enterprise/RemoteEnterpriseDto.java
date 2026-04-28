package com.swd.ljdw.api.pojo.user.enterprise;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/7
 */
@Data
@ApiModel("获取企业列表接口响应实体")
public class RemoteEnterpriseDto {
    @ApiModelProperty("企业id")
    private Long entId;
    @ApiModelProperty("企业名称")
    private String entName;
}
