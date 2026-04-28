package com.swd.ljdw.device.entity.po.statistical;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 客户设备待续费统计
 * @author: yanliang
 * @create: 2025-05-21 10:50
 **/
@Data
@TableName ("t_device_wait_renewal_statistical")
@Accessors (chain = true)
public class DeviceWaitRenewalStatistical extends DeviceStatisticalBase {

	@ApiModelProperty ("主键id")
	@TableId (value = "id", type = IdType.AUTO)
	private Integer id;

	@ApiModelProperty ("周活跃设备数，当周最后1天前连续7天有上线记录的设备总数")
	@TableField ("ent_id")
	private Long entId;

	@ApiModelProperty ("客户待续费设备总量")
	@TableField ("wait_renewal_count")
	private Integer waitRenewalCount;
}
