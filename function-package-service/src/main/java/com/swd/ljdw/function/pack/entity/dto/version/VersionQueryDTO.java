package com.swd.ljdw.function.pack.entity.dto.version;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本查询入参")
public class VersionQueryDTO extends TimeRangePageDto {

    @ApiModelProperty(value = "版本名称")
    private String versionName;

    @ApiModelProperty(value = "版本类型")
    private Integer versionType;

    @ApiModelProperty(value = "版本内容")
    private String versionContent;

    @ApiModelProperty(value = "是否上架：1.是 0.否")
    private Integer onSale;

    @ApiModelProperty(value = "企业id")
    private Long entId;

    @ApiModelProperty(value = "设备类型ID")
    private Integer machineTypeId;

}