package com.swd.ljdw.user.entity.pojo;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description 司机打卡汇总DTO
 * @Author ZCone
 * @Since 2023/6/25 16:53
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("司机打卡汇总DTO")
public class DriverPunchStaDTO extends CommonBaseReq {

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("司机id")
    private Long driverId;

    @ApiModelProperty("司机名称")
    private String driverName;

    @ApiModelProperty("司机卡号")
    private String cardNumber;

    @ApiModelProperty("设备id")
    private Long carId;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("设备归属组织id")
    private Long entId;

    @ApiModelProperty("设备归属组织昵称")
    private String belongName;

    @ApiModelProperty("是否包含下级：1.是 0.否")
    private Integer isChild;

    @ApiModelProperty("地图类型")
    private Integer mapType;

    @ApiModelProperty("开始打卡时间")
    private String startPunchTime;

    @ApiModelProperty("结束打卡时间")
    private String endPunchTime;

    @ApiModelProperty("开始退卡时间")
    private String startWithdrawalTime;

    @ApiModelProperty("结束退卡时间")
    private String endWithdrawalTime;
    
    private List<Long> carIds;

}
