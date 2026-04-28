package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description 客户权限配置
 * @Author ZCone
 * @Since 2023/2/17 10:11
 */
@Data
@ApiModel("客户权限配置插入请求实体")
public class EntAuthConfigInsertReqDto {

    @ApiModelProperty(value = "客户id", required = true)
    @NotNull(message = "entId must not be null")
    private Long entId;

    @ApiModelProperty(value = "配置项列表：1 出围栏断油电 2 入围栏断油电", required = true)
    @NotNull(message = "configItem must not be null")
    private List<Integer> configItem;

    @ApiModelProperty(value = "是否包含下级")
    private Boolean isChild;

    @ApiModelProperty(value = "备注")
    private String remark;

}
