package com.swd.ljdw.device.entity.po.statistical;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @description: 设备统计归档实体类
 * @author: 可替换为实际作者
 * @create: 可替换为实际创建时间
 **/
@EqualsAndHashCode (callSuper = true)
@Data
@Accessors (chain = true)
@TableName ("t_device_monthly_statistical_archive")
@ApiModel (value = "DeviceMonthlyStatisticalArchive对象", description = "设备统计归档")
public class DeviceMonthlyStatisticalArchive extends DeviceStatisticalBase {

	@ApiModelProperty ("主键id")
	@TableId (value = "id", type = IdType.AUTO)
	private Integer id;

	@ApiModelProperty ("设备id")
	@TableField ("car_id")
	private Long carId;

	@ApiModelProperty ("统计类型  0导入激活设备 1流失设备")
	@TableField ("statistical_type")
	private Integer statisticalType;
}
