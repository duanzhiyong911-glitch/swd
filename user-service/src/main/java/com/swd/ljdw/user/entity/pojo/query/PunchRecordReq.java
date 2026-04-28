package com.swd.ljdw.user.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 打卡统计
 *
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PunchRecordReq extends CommonBaseReq {

    @ApiModelProperty(value = "车辆ID")
    private Long carId;

	@ApiModelProperty(value = "设备IMEI")
	private String imei;

    @ApiModelProperty(value = "打卡类型，0: 上班；1: 下班")
    private Integer type;

    @ApiModelProperty(value = "状态，0：正常，1: 早退，2: 迟到，默认0")
    private Integer state;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "分组编号")
    private Integer groupId;
    @ApiModelProperty(value = "目标组织ID")
    private Long entId;
    @ApiModelProperty(value = "是否显示地址信息")
    private Boolean addressFlag;
    @ApiModelProperty(value = "是否包含下级")
    private Boolean subFlag;
}
