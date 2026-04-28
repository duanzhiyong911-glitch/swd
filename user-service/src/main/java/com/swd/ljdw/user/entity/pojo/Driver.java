package com.swd.ljdw.user.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 司机
 * @Author ZCone
 * @Since 2023/6/20 15:45
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Driver {

    @ApiModelProperty("主键id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty("司机名称")
    @TableField("driverName")
    private String driverName;

    @ApiModelProperty("司机卡号（RFID号码）")
    @TableField(value = "cardNumber", updateStrategy = FieldStrategy.IGNORED)
    private String cardNumber;

    @ApiModelProperty("司机归属部门id")
    @TableField("belongEntId")
    private Long belongEntId;

    @ApiModelProperty("司机归属昵称")
    @TableField("belongName")
    private String belongName;

    @ApiModelProperty("联系电话")
    @TableField(value = "phone", updateStrategy = FieldStrategy.IGNORED)
    private String phone;

    @ApiModelProperty("邮箱")
    @TableField(value = "email", updateStrategy = FieldStrategy.IGNORED)
    private String email;

    @ApiModelProperty("地址")
    @TableField(value = "address", updateStrategy = FieldStrategy.IGNORED)
    private String address;

    @ApiModelProperty("备注")
    @TableField(value = "remark", updateStrategy = FieldStrategy.IGNORED)
    private String remark;

    @ApiModelProperty("员工号")
    @TableField(value = "employeeNumber")
    private String employeeNumber;

    @ApiModelProperty("身份证")
    @TableField(value = "idCard")
    private String idCard;

    @ApiModelProperty("群组名称")
    @TableField(value = "groupName")
    private String groupName;

    @ApiModelProperty("地区")
    @TableField(value = "region")
    private String region;

    @ApiModelProperty("库存仓")
    @TableField(value = "hub")
    private String hub;

    @ApiModelProperty("创建时间，UTC")
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty("更新时间，UTC")
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField("objectId")
    private Long objectId;

    @TableField("objectType")
    private Integer objectType;

}
