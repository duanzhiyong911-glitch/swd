package com.swd.ljdw.function.pack.entity.dto.version;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本删除入参")
public class VersionDeleteDTO {

    @ApiModelProperty(value = "主键id")
    private Long versionId;

}