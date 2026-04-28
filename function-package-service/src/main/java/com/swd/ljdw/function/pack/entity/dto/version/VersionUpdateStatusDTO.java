package com.swd.ljdw.function.pack.entity.dto.version;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本修改状态入参")
public class VersionUpdateStatusDTO {

    @ApiModelProperty(value = "版本id", required = true)
    private Long versionId;

    @ApiModelProperty("销售状态：1.启用 0.禁用")
    private Integer onSale;

    @ApiModelProperty("排序号")
    private Integer sort;

}
