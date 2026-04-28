package com.swd.ljdw.device.entity.po.statistical;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @description: 设备留存率统计实体类
 * @author: yanliang
 * @create: 2025-07-26 09:54
 **/

@Data
@Accessors (chain = true)
@TableName ("t_device_retention_rate_statistical")
public class DeviceRetentionRateStatistical extends DeviceStatisticalBase {
	/**
	 * 主键ID，自增
	 */
	@TableId (value = "id", type = IdType.AUTO)
	private Integer id;

	/**
	 * 设备导入激活数
	 */
	@TableField (value = "import_count", fill = FieldFill.DEFAULT)
	private Integer importCount;

	/**
	 * 本次设备导入数中，次月上线过一次的设备数量
	 */
	@TableField(value = "next_online_count", fill = FieldFill.DEFAULT)
	private Integer nextOnlineCount;

	/**
	 * 设备留存率
	 */
	@TableField(value = "statistical_rate", fill = FieldFill.DEFAULT)
	private BigDecimal statisticalRate;

	/**
	 * 周期 （如日期为2025-05-01，周期为1 则代表5月份激活设备次月（第1月）留存率，依次类推）
	 */
	@TableField(value = "period", fill = FieldFill.DEFAULT)
	private Integer period;
}
