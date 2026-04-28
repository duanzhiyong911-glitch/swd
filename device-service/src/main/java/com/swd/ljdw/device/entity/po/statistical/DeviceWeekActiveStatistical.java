package com.swd.ljdw.device.entity.po.statistical;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 周活跃设备统计信息
 * @author: yanliang
 * @create: 2025-05-21 10:41
 **/
@Data
@Accessors (chain = true)
@TableName ("t_device_week_active_statistical")
public class DeviceWeekActiveStatistical extends DeviceStatisticalBase{

	@ApiModelProperty ("主键id")
	@TableId (value = "id", type = IdType.AUTO)
	private Integer id;

	@ApiModelProperty ("周活跃设备数，当周最后1天前连续7天有上线记录的设备总数")
	@TableField ("week_active_count")
	private Integer weekActiveCount;

	@ApiModelProperty ("当月第几周")
	@TableField ("week_count")
	private Integer weekCount;

}
