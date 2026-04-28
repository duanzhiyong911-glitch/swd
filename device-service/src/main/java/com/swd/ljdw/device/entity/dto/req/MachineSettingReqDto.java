package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("型号配置信息请求实体")
public class MachineSettingReqDto extends TimeRangePageDto {

    @ApiModelProperty(value = "型号名称")
    private String machineTypeName;

    @ApiModelProperty(value = "设备类型：1-有线设备，2-无线设备，3-视频设备")
    private Integer deviceType;

    @ApiModelProperty(value = "类型")
    private Boolean wireless;

    @ApiModelProperty(value = "是否是视频设备,否：0，是：1")
    private Integer machineType;

    @ApiModelProperty(value = "是否是基础型号,否：0，是：1")
    private Boolean baseType;

    @ApiModelProperty(value = "是否是我司型号,否：0，是：1")
    private Boolean myCompanyType;

    @ApiModelProperty(value = "协议")
    private List<String> protocols;

    @ApiModelProperty(value = "是否展示：0-不展示，1-展示")
    private Integer isDisplay;

    @ApiModelProperty(value = "型号ID列表")
    private List<Integer> machineTypeIds;

    @ApiModelProperty(value = "版本ID")
    private Long versionId;
}

