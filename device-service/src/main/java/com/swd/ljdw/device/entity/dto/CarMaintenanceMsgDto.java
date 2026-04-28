package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.commons.service.FkInfoSource;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * 里程保养消息
 *
 * @author saiuna
 * @date 2021-04-27 09:55:31
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CarMaintenanceMsgDto implements Serializable, FkInfoSource {


	private static final long serialVersionUID = 8861415311698793140L;
	/**
	 * pk
	 */
	@ApiModelProperty("消息id")
	private String maintainMsgId;
	/**
	 * 车辆编号
	 */
	@ApiModelProperty("设备id")
	private Long carId;
	/**
	 * 设备名称
	 */
	@ApiModelProperty("设备名称")
	private String machineName;
	/**
	 * 归属id
	 */
	@ApiModelProperty("归属id")
	private Long fkId;
	/**
	 * 归属id类型
	 */
	@ApiModelProperty("归属id类型")
	private Integer fkIdType;
	/**
	 * 创建时间
	 */
	@ApiModelProperty("创建时间")
	private String createTime;
	/**
	 * 0 已读
	 */
	@ApiModelProperty("是否已读")
	private Boolean readFlag;
	/**
	 * 备注
	 */
	@ApiModelProperty("备注")
	private String remark;
	/**
	 * 提醒状态 1：首次达到100km， 2： 达到指定里程， 3：邮箱设定前3天，4到达邮箱指定日期
	 */
	@ApiModelProperty("提醒状态 1：首次达到100km， 2： 达到指定里程， 3：邮箱设定前3天，4到达邮箱指定日期")
	private Integer state;
	@ApiModelProperty("里程")
	private BigDecimal mileages;

	/**保养日期*/
	@ApiModelProperty("保养日期")
	private String nextTime;
	/**保养里程*/
	@ApiModelProperty("保养里程")
	private Integer nextMileage;

	@ApiModelProperty(value = "类型：类型：0综合；1里程；2日期" )
	private Integer type;


	@ApiModelProperty(value = "保养状态：0启用、1关闭、2已预警、3已失效" )
	private Integer maintenanceStatus;

	@ApiModelProperty("禁用")
	private Boolean disable;

	/**是否开启邮箱提醒*/
	@ApiModelProperty("是否开启邮箱提醒")
	private Boolean notice;

	@ApiModelProperty(value = "业务： 所属用户" )
	private String userName;

	public CarMaintenanceMsgDto(String maintainMsgId, String utcNowTime, CarMaintenance carMaintenance) {
		this.maintainMsgId = maintainMsgId;
		this.createTime = utcNowTime;
		this.carId = carMaintenance.getCarId();
		this.machineName = carMaintenance.getMachineName();
		this.readFlag = Boolean.FALSE;
		this.remark = carMaintenance.getRemark();
		this.state = carMaintenance.getRemindKind();
		if (Objects.nonNull(carMaintenance.getMileages())) {
			this.mileages = carMaintenance.getMileages();
		}
		this.notice = carMaintenance.getNotice();
		if (Objects.nonNull(carMaintenance.getNextMileage())) {
			this.nextMileage = carMaintenance.getNextMileage().intValue();
		}
		if (Objects.nonNull(carMaintenance.getNextTime())) {
			this.nextTime = carMaintenance.getNextTime();
		}
	}
}
