package com.swd.ljdw.device.entity.pojo.tree;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.api.pojo.device.MachineChannelVo;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * 车辆树结构
 * @author Leon 
 * 2017年9月12日 下午3:37:04
 */
@Data
@ToString
public class TreeCar implements Comparable<TreeCar>{
	@ApiModelProperty("车辆id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long carId;
	@ApiModelProperty("车辆imei")
	private String imei;
	@ApiModelProperty("用户id")
	private Long userId;
	@ApiModelProperty("车辆分组id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long carGroupId;
	@ApiModelProperty("车牌号")
	private String carNO;
	@ApiModelProperty("设备名称")
	private String machineName;
	@ApiModelProperty("设备类型")
	private Integer machineType;
	@ApiModelProperty("车辆类型")
	private Integer carType;
	@ApiModelProperty("激活时间")
	private String activeTime;
	@ApiModelProperty("服务时间")
	private String serviceTime;
	@ApiModelProperty("用户到期时间")
	private String customExpireTime;
	@ApiModelProperty("平台到期时间")
	private String platformTime;
	@ApiModelProperty("车辆状态")
	private Integer serviceState;
	@ApiModelProperty("是否是无线")
	private Boolean wireless;
	@ApiModelProperty("车辆状态")
	private CarStatusDto carStatus;
	@ApiModelProperty("是否绑定电子围栏")
	private Boolean boundFence;
	@ApiModelProperty("是否激活")
	private Integer status;
	@ApiModelProperty("设备类型 ，1普通设备，2视频设备")
	private Integer deviceType;
	@ApiModelProperty("企业id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long entId;
	@ApiModelProperty("部门id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long deptId;
	@ApiModelProperty("过期天数")
	private Integer expireDay;
	@ApiModelProperty("设备类型归属")
	private Integer machineTypeAscription;
	@ApiModelProperty("通道信息")
	private List<MachineChannelVo> channels;
	@ApiModelProperty("流量使用情况")
	private Integer dataStatus;
	@ApiModelProperty("已用流量")
	private String usedDataSize;
	@ApiModelProperty("总流量")
	private String totalDataSize;
	@ApiModelProperty("设备版本")
	private Integer packVersion;

	@Override
	public int compareTo(TreeCar tc) {
		if(this.getCarStatus()!=null&&tc.getCarStatus()!=null){
			if(this.getCarStatus().getOnline()==1&&tc.getCarStatus().getOnline()==1){
				return this.getCarStatus().getSpeed().compareTo(tc.getCarStatus().getSpeed());
			}else{
				return this.getCarStatus().getOnline().compareTo(tc.getCarStatus().getOnline());
			}
		}else if(this.getCarStatus()!=null&&tc.getCarStatus()==null){
			return 1;
		}else if(this.getCarStatus()==null&&tc.getCarStatus()==null){
			return 0;
		}
		
		return -1;
	}

}
