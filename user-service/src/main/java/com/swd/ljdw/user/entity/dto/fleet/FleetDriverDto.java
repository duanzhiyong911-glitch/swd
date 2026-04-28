package com.swd.ljdw.user.entity.dto.fleet;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author huangjd
 * @date 2024/7/5 16:29
 */
@ApiModel(value = "车队用户司机列表")
@Data
@TableName("t_fleet_drives_info")
public class FleetDriverDto {

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("first名字")
    private String firstName;

    @ApiModelProperty("last名字")
    private String lastName;

    @ApiModelProperty("电话号码")
    private String phone;

    @ApiModelProperty("司机license：1.驾驶证")
    private Integer licenseDriver;

    @ApiModelProperty("生日")
    private String birthDate;

    @ApiModelProperty("年龄")
    private String age;

    @ApiModelProperty("aadhar号码(身份证号码)")
    private String aadharNo;

    @ApiModelProperty("license号码(驾驶证号码)")
    private String licenseNo;

    @ApiModelProperty("license时间")
    private String licenseIssueDate;

    @ApiModelProperty("license过期时间")
    private String licenseExpiryDate;

    private Long entId;
}
