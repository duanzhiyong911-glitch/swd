package com.swd.ljdw.function.pack.entity.dto.versionAgent;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本代理配置表查询入参")
public class VersionAgentConfigQueryDTO extends TimeRangePageDto {

    @ApiModelProperty("企业id")
    private Long entId;

}