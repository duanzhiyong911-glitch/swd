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
@ApiModel("政企设备搜索分页请求实体")
public class SearchGovernmentEnterpriseDevicePageReqDto extends TimeRangePageDto {
    @ApiModelProperty("部门id")
    private Long entId;
    @ApiModelProperty("查询类型 1-设备名称 2-imei 3-车牌号 4-SimNo")
    private Integer queryType;
    @ApiModelProperty("查询字符串")
    private List<String> queryStrList;
    @ApiModelProperty("时间类型 1-导入时间 2-激活时间 3-到期时间")
    private Integer timeType;
    @ApiModelProperty("设备类型")
    private Integer machineTypeId;
    @ApiModelProperty("状态 1：在线 2：离线 3：未用 4：到期，不传代表不按状态过滤")
    private Integer state;
    @ApiModelProperty("排序字段 1-激活时间 2-到期时间 3-油耗 4-里程")
    private Integer orderBy;
    @ApiModelProperty("是否顺序")
    private Boolean asc;
    @ApiModelProperty("carId")
    private Long carId;
    @ApiModelProperty("地图类型")
    private Integer mapType;
}
