package com.swd.ljdw.user.entity.pojo.kingmed;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 金域医学-调拨记录入参
 * @Author ZCone
 * @Since 2022/8/9 11:48
 */
@Data
public class AssetsAllocationDto extends TimeRangePageDto {

    @ApiModelProperty(value = "调拨id")
    private Long allocationId;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "调出省份")
    private String fromProvince;

    @ApiModelProperty(value = "调出日期（UTC+8）")
    private String fromDate;

    @ApiModelProperty(value = "调入省份")
    private String toProvince;

    @ApiModelProperty(value = "调入日期（UTC+8）")
    private String toDate;

    @ApiModelProperty(value = "产权归属")
    private String proprietary;

    @ApiModelProperty(value = "设备类型")
    private String assetsType;

    @ApiModelProperty(value = "归属部门")
    private String department;

    @ApiModelProperty(value = "记录创建时间")
    private String createTime;

    @ApiModelProperty(value = "记录更新时间")
    private String updateTime;
}
