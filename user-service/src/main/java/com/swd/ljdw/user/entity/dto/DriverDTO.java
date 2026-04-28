package com.swd.ljdw.user.entity.dto;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 司机DTO
 * @Author ZCone
 * @Since 2023/6/20 15:52
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("司机DTO")
public class DriverDTO extends TimeRangePageDto {

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("司机名称")
    private String driverName;

    @ApiModelProperty("司机卡号（RFID号码）")
    private String cardNumber;

    @ApiModelProperty("司机归属组织id")
    private Long belongEntId;

    @ApiModelProperty("司机归属组织昵称")
    private String belongName;

    @ApiModelProperty("联系电话")
    private String phone;

    @ApiModelProperty("邮箱")
    private String email;

    @ApiModelProperty("地址")
    private String address;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("是否包含下级：1.是 0.否")
    private Integer isChild;

    @ApiModelProperty("员工号")
    private String employeeNumber;

    @ApiModelProperty("身份证")
    private String idCard;

    @ApiModelProperty("群组名称")
    private String groupName;

    @ApiModelProperty("地区")
    private String region;

    @ApiModelProperty("库存仓")
    private String hub;
    
    private String parentLink;

}
