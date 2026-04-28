package com.swd.ljdw.device.entity.po.statistical;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @description: 设备统计公用字段信息
 * @author: yanliang
 * @create: 2025-05-21 10:47
 **/

@Data
public class DeviceStatisticalBase {

	@ApiModelProperty ("数据统计日期 （如2025-05-01，代表5月，其他月份依此类推）")
	@TableField ("statistical_date")
	private Date statisticalDate;

	@ApiModelProperty ("更新时间")
	@TableField ("update_time")
	private Date updateTime;

	@ApiModelProperty ("创建时间")
	@TableField ("create_time")
	private Date createTime;

}
