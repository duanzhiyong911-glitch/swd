package com.swd.ljdw.device.entity.pojo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author saiuna
 * @date 2021-04-21 15:33:47
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CarMaintenance implements Serializable {

	private static final long serialVersionUID = -2599959651694215617L;
	@JsonSerialize(using = ToStringSerializer.class)
	private Long maintenanceId;

	@ApiModelProperty(value = "车辆编号")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long carId;

	@ApiModelProperty(value = "归属ID" )
	@JsonSerialize(using = ToStringSerializer.class)
	private Long fkId;
	@ApiModelProperty(value = "归属ID类型 1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id" )
	private Integer fkIdType;

	@ApiModelProperty(value = "车俩名称， 可单独修改该名称，不影响原设备名称" )
	private String machineName;

	@ApiModelProperty(value = "上次保养里程" )
	private BigDecimal preMileage;

	@ApiModelProperty(value = "下次保养里程" )
	private BigDecimal nextMileage;

	@ApiModelProperty(value = "上次保养日期" )
	private String preTime;

	@ApiModelProperty(value = "下次保养日期" )
	private String nextTime;

	@ApiModelProperty(value = "创建时间" )
	private String createTime;

	@ApiModelProperty(value = "更新时间" )
	private String updateTime;

	@ApiModelProperty(value = "是否通知 1 邮箱通知+站内通知，0： 仅在站内通知" )
	private Boolean notice;

	@ApiModelProperty(value = "是否禁用 1禁用 0 否" )
	private Boolean disable;

	@ApiModelProperty(value = "当前里程" )
	private BigDecimal mileages;

	@ApiModelProperty(value = "业务： 所属用户" )
	private String userName;

    /*是否有效，保养里程有且有效， 或保养日期有且有效*/
    @ApiModelProperty(value = "是否有效，保养里程有且有效， 或保养日期有且有效")
    private Boolean invalid;

    @ApiModelProperty(value = "状态")
    private String state;

    @ApiModelProperty(value = "备注")
    private String remark;

	@ApiModelProperty(value = "提醒类型")
	private Integer remindKind;

	@ApiModelProperty(value = "imei")
	private String imei;

	@ApiModelProperty(value = "用户名，可更改的，非账号名userName" )
	private String name;

	@ApiModelProperty(value = "类型：类型：0综合；1里程；2日期" )
	private Integer type;

	@ApiModelProperty(value = "同步推送给终端用户 0.关闭 1.开启" )
	private Integer pushEndUser;

	@ApiModelProperty(value = "保养状态：0启用、1关闭、2已预警、3已失效" )
	private Integer maintenanceStatus;

}
