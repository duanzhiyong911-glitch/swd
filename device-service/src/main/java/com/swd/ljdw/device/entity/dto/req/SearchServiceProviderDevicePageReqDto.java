package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/4
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("服务商设备搜索分页请求实体")
public class SearchServiceProviderDevicePageReqDto extends TimeRangePageDto {
    @ApiModelProperty("企业id")
    private Long entId;
    @ApiModelProperty("查询类型 1-设备名称 2-imei 3-车牌号 4-SimNo 5-iccId")
    private Integer queryType;
    @ApiModelProperty("查询字符串")
    private List<String> queryStrList;
    @ApiModelProperty("carId")
    private Long carId;
    @ApiModelProperty("地图类型")
    private Integer mapType;
}
