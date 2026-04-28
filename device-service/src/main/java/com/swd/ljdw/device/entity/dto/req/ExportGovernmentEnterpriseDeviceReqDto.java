package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/5
 */
@Data
@ApiModel("导出政企设备列表请求实体")
public class ExportGovernmentEnterpriseDeviceReqDto {
    @ApiModelProperty("组织id")
    private Long entId;
    @ApiModelProperty("查询类型 1-设备名称 2-imei 3-车牌号 4-SimNo")
    private Integer queryType;
    @ApiModelProperty("查询字符串")
    private List<String> queryStrList;
    @ApiModelProperty("地图类型")
    private Integer mapType;
}
