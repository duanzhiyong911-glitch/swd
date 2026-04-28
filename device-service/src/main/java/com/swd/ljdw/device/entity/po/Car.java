package com.swd.ljdw.device.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 车辆
 *
 * @author Leon
 * 2017年8月18日 下午5:48:32
 */
@Data
@TableName("tcar")
public class Car {

    @TableId("carId")
    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "用户id")
    @TableField(value = "userId")
    private Long userId;

	@ApiModelProperty(value = "设备型号")
    @TableField(value = "machineType")
	private Integer machineType;

    @ApiModelProperty(value = "车辆类型")
    @TableField(value = "carType")
    private Integer carType;

    @ApiModelProperty(value = "imei")
    @TableField(value = "imei")
    private String imei;

	@ApiModelProperty(value = "设备名称")
    @TableField(value = "machineName")
	private String machineName;

	@ApiModelProperty(value = "车牌号")
    @TableField(value = "carNO")
    private String carNO;

    @ApiModelProperty(value = "密码")
    @TableField(value = "password")
    private String password;

    @ApiModelProperty(value = "sim卡号")
    @TableField(value = "simNO")
    private String simNO;

    @ApiModelProperty(value = "imsi号")
    @TableField(value = "imsi")
    private String imsi;

    @ApiModelProperty(value = "iccid")
    @TableField(value = "iccid")
    private String iccid;

    @ApiModelProperty(value = "添加时间")
    @TableField(value = "joinTime")
    private String joinTime;

    @ApiModelProperty(value = "激活时间")
    @TableField(value = "activeTime")
    private String activeTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "updateTime")
    private String updateTime;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "createTime")
    private String createTime;

	@ApiModelProperty(value = "服务状态 0: 未过期 1：已过期超过七天 2：已过期，过期时间七天内")
    @TableField(value = "serviceState")
	private Integer serviceState;

    @ApiModelProperty(value = "服务时间")
    @TableField(value = "serviceTime")
    private String serviceTime;

    @ApiModelProperty(value = "serviceTime 返回是年月日 ，这个字段返回的是年月日时分秒")
    @TableField(value = "serviceTimeOrigin")
    private String serviceTimeOrigin;

    @ApiModelProperty(value = "用户到期时间")
    @TableField(value = "customExpireTime")
    private String customExpireTime;

    @ApiModelProperty(value = "customExpireTime 返回是年月日 ，这个字段返回的是年月日时分秒")
    @TableField(value = "customExpireTimeDay")
    private String customExpireTimeDay;

    @ApiModelProperty(value = "平台时间")
    @TableField(value = "platformTime")
    private String platformTime;

    @ApiModelProperty(value = "销售时间")
    @TableField(value = "saleTime")
    private String saleTime;

    @ApiModelProperty(value = "车主手机")
    @TableField(value = "driverTel")
    private String driverTel;

    @ApiModelProperty(value = "车主姓名")
    @TableField(value = "driverName")
    private String driverName;

    @ApiModelProperty(value = "邮箱")
    @TableField(value = "email")
    private String email;

    @ApiModelProperty(value = "地址")
    @TableField(value = "address")
    private String address;

	@ApiModelProperty(value = "备注")
    @TableField(value = "remark")
	private String remark;

    @ApiModelProperty(value = "经销商备注")
    @TableField(value = "agentRemark")
    private String agentRemark;

    @ApiModelProperty(value = "短号")
    @TableField(value = "shortPhone")
    private String shortPhone;

	@ApiModelProperty(value = "所属分组id")
    @TableField(value = "carGroupId")
	private Integer carGroupId;

	@ApiModelProperty(value = "油量")
    @TableField(value = "fuelConsumption")
	private Double fuelConsumption;

	@ApiModelProperty(value = "imei号登录状态")
    @TableField(value = "imeiLoginFlag")
	private Integer imeiLoginFlag;

	@ApiModelProperty(value = "是否视频设备类型：1.是 0.否")
    @TableField(value = "deviceType")
	private Integer deviceType;

	@ApiModelProperty(value = "C端服务状态：0.无 1.服务激活 2.服务未激活")
    @TableField(value = "clientServiceStatus")
	private Integer clientServiceStatus;

    @ApiModelProperty("企业id")
    @TableField(value = "ent_id")
    private Long entId;

    @ApiModelProperty("部门id")
    @TableField(value = "dept_id")
    private Long deptId;
    
    @ApiModelProperty("是否在线 1、3在线，0、4离线")
    private Integer online;

    @ApiModelProperty("版本类型 1：标准版 2：基础版")
    @TableField(value = "packVersion")
    private Integer packVersion;

    @ApiModelProperty("版本id")
    @TableField(value = "versionId")
    private Long versionId;

    private String imeiReverse;
    private String machineNameReverse;

    private String carNOReverse;
    private String simNOReverse;

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((carId == null) ? 0 : carId.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        Car other = (Car) obj;
        if (carId == null) {
            return other.carId == null;
        } else {
            return carId.equals(other.carId);
        }
    }
}
