package com.swd.ljdw.device.entity.po.statistical;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @description: 客户设备待续费详表
 * @author: yanliang
 * @create: 2025-11-19 15:36
 **/
@Data
@Accessors(chain = true)
@TableName ("t_device_wait_renewal_detail")
public class DeviceWaitRenewalDetail  {

	@TableId (value = "id", type = IdType.AUTO)
	private Integer id;

	@TableField ("ent_id")
	private Long entId;

	@TableField ("imei")
	private String imei;

	/**
	 * 详情类型 0月指标待续费设备详情 1经销商待续费设备详情
	 */
	@TableField ("type")
	private String type;

	@TableField ("statistical_date")
	private Date statisticalDate;

	@TableField ("update_time")
	private Date updateTime;

	@TableField ("create_time")
	private Date createTime;
}
