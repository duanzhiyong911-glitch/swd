package com.swd.ljdw.device.entity.po.statistical;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @description: 设备月分析统计信息
 * @author: yanliang
 * @create: 2025-05-21 10:26
 **/

@EqualsAndHashCode (callSuper = true)
@Data
@Accessors (chain = true)
@TableName ("t_device_month_analysis_statistical")
public class DeviceMonthAnalysisStatistical extends DeviceStatisticalBase{

	@ApiModelProperty ("主键id")
	@TableId (value = "id", type = IdType.AUTO)
	private Integer id;

	@ApiModelProperty ("设备导入数，当月新激活的设备数量")
	@TableField ("new_import_count")
	private Integer newImportCount;

	@ApiModelProperty ("月活跃设备，当月上过线的设备总量")
	@TableField ("month_active_count")
	private Integer monthActiveCount;

	@ApiModelProperty ("设备流失量，上个月有上线，但当月没有上线的设备总量")
	@TableField ("loss_count")
	private Integer lossCount;

	@ApiModelProperty ("未续费设备总量，当月新开始处于未续费（停止服务）状态的设备总量")
	@TableField ("unrenewed_count")
	private Integer unrenewedCount;

	@ApiModelProperty ("待续费设备总量，当月进入未续费状态，需要续费的设备总量")
	@TableField ("wait_renewal_count")
	private Integer waitRenewalCount;

	@ApiModelProperty ("设备续费率，百分比（如95.5表示95.5%）")
	@TableField ("renewal_rate")
	private BigDecimal renewalRate;

	/*---------------------------------------------新加7月指标---------------------------------------------*/
	@ApiModelProperty ("已续费设备总量 7月份新加")
	@TableField ("renewed_count")
	private Integer renewedCount;

	@ApiModelProperty ("仅使用硬件设备，使用cmp(iot)平台的卡，并且本月使用流量大于0的设备总量 7月份新加")
	@TableField ("not_used_iot")
	private Integer notUsedIot;
	/*---------------------------------------------新加7月指标---------------------------------------------*/


}
