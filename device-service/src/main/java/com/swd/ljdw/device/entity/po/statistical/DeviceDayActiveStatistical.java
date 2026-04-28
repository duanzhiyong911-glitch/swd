package com.swd.ljdw.device.entity.po.statistical;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 日活跃设备统计信息
 * @author: yanliang
 * @create: 2025-05-21 10:45
 **/

@Data
@TableName ("t_device_day_active_statistical")
@Accessors (chain = true)
public class DeviceDayActiveStatistical extends DeviceStatisticalBase {

	@ApiModelProperty ("主键id")
	@TableId (value = "id", type = IdType.AUTO)
	private Integer id;

	@ApiModelProperty ("日活跃设备数")
	@TableField ("day_active_count")
	private Integer dayActiveCount;
}
