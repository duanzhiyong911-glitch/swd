package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 司机VO
 * @Author ZCone
 * @Since 2023/6/20 15:52
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverVO {

    @ApiModelProperty("主键id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty("司机卡号（RFID号码）")
    private String driverName;

    @ApiModelProperty("司机卡号")
    private String cardNumber;

    @ApiModelProperty("司机归属用户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long belongEntId;

    @ApiModelProperty("司机归属昵称")
    private String belongName;

    @ApiModelProperty("联系电话")
    private String phone;

    @ApiModelProperty("邮箱")
    private String email;

    @ApiModelProperty("地址")
    private String address;

    @ApiModelProperty("备注")
    private String remark;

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

    @ApiModelProperty("创建时间，UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty("更新时间，UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

}
