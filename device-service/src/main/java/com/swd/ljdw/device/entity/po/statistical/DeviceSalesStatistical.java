package com.swd.ljdw.device.entity.po.statistical;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @description: 设备销售统计信息
 * @author: yanliang
 * @create: 2025-05-23 13:53
 **/

@Data
@Accessors(chain = true)
@TableName("t_device_sales_statistical")
public class DeviceSalesStatistical extends DeviceStatisticalBase {

	@ApiModelProperty ("主键id")
	@TableId (value = "id", type = IdType.AUTO)
	private Integer id;

	@ApiModelProperty("客户id")
	@TableField("ent_id")
	private Long entId;

	@ApiModelProperty("客户账号")
	@TableField("user_account")
	private String userAccount;

	@ApiModelProperty("客户名称")
	@TableField("user_name")
	private String userName;

	@ApiModelProperty(value = "业务员")
	@TableField("sales_person")
	private String salesPerson;

	@ApiModelProperty("所属业务员账号")
	@TableField("sales_person_account")
	private String salesPersonAccount;

	@ApiModelProperty("客户设备流失量（上个月有上线，但当月没有上线的设备总量）")
	@TableField("loss_count")
	private Integer lossCount;

	@ApiModelProperty("未续费设备总量（当月新开始处于未续费（停止服务）状态的设备总量）")
	@TableField("unrenewed_count")
	private Integer unrenewedCount;

	@ApiModelProperty("下个月设备预测到期量（预计下个月将要停止服务的设备总量）")
	@TableField("next_month_expire")
	private Integer nextMonthExpire;

	@ApiModelProperty("设备续费率")
	@TableField("renewal_rate")
	private BigDecimal renewalRate;

	@ApiModelProperty("仅使用硬件设备，使用cmp(iot)平台的卡，并且本月使用流量大于0的设备总量")
	@TableField("not_used_iot")
	private Integer notUsedIot;

	@ApiModelProperty("客户设备总数(包含下级，设备 !=已过期、未激活)")
	@TableField("total_device")
	private Integer totalDevice;

	@ApiModelProperty("客户直属设备数（设备状态 !=已过期、未激活）")
	@TableField("owned_device")
	private Integer ownedDevice;

	@ApiModelProperty("客户设备月活跃量(直属设备)")
	@TableField("month_active_count")
	private Integer monthActiveCount;

	@ApiModelProperty("客户待续费直属设备总量（当月将要停止服务的设备总量）")
	@TableField("wait_renewal_count")
	private Integer waitRenewalCount;

	@ApiModelProperty("统计类型 0 经销商用户 1普通用户")
	@TableField("statistical_type")
	private Integer statisticalType;

}
