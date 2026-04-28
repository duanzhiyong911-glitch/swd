package com.swd.ljdw.device.entity.po.statistical;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 设备召回率
 * @author: yanliang
 * @create: 2025-07-28 10:11
 **/

@Data
@Accessors(chain = true)
@TableName ("t_device_recall_statistical")
public class DeviceRecallStatistical extends DeviceStatisticalBase {

	/**
	 * 主键ID
	 */
	@TableId (value = "id", type = IdType.AUTO)
	private Integer id;

	/**
	 * 设备流失量
	 */
	@TableField (value = "lose_count", fill = FieldFill.INSERT_UPDATE)
	private Integer loseCount = 0;

	/**
	 * 设备召回量：本次流失设备中，次月上线过一次的设备数量
	 */
	@TableField(value = "next_online_count", fill = FieldFill.INSERT_UPDATE)
	private Integer nextOnlineCount = 0;

	/**
	 * 周期 （如日期为2025-05-01，周期为1 则代表5月份流失设备次月（第1月）召回量，依次类推）
	 */
	private Integer period;

}
