package com.swd.ljdw.function.pack.entity.dto.version;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本新增入参")
public class VersionSaveDTO {

    @ApiModelProperty(value = "版本名称", required = true)
    private String versionName;

    @ApiModelProperty(value = "版本类型：1.免费试用 2.付费导入", required = true)
    private Integer versionType;

    @ApiModelProperty(value = "版本内容")
    private String versionContent;

    @ApiModelProperty(value = "企业id", required = true)
    private Long entId;

    @ApiModelProperty(value = "版本周期新增入参列表", required = true)
    private List<VersionPeriodSaveDTO> periodSaveDTOs;

    @ApiModelProperty(value = "功能id列表")
    private List<Long> funcIdList;

}