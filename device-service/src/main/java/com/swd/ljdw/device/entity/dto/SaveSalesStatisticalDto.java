package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.device.entity.po.statistical.DeviceSalesStatistical;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * @description: 销售设备汇总 以下map key均为 企业id
 * @author: yanliang
 * @create: 2025-08-25 11:55
 **/
@Data
@Accessors(chain = true)
public class SaveSalesStatisticalDto {

	/**
	 * 客户设备流失量（上个月流失设备数量）
	 */
	private Map<Long, Integer> lossCountMap;

	/**
	 * 客户未续费设备总量（待续费-已续费）
	 */
	private Map<Long, Integer> notRenewalMap;

	/**
	 * 客户下个月待续费设备总量
	 */
	private Map<Long, Integer> nextMonthExpireMap;

	/**
	 * 客户设备续费率=（客户待续费设备总量-未续费设备总量）/待续费设备总量
	 */
	private Map<Long, Double> renewalRateMap;

	/**
	 * 客户使用了b端的设备 并且使用了cmp卡当月有流量使用情况的设备总量
	 */
	private Map<Long, Integer> notUsedIotMap;

	/**
	 * 8月新指标 查询客户设备总数(包含下级，设备 !=已过期、未激活)
	 */
	private Map<Long, Integer> totalDeviceMap;
	/**
	 * 8月新指标 查询客户直属设备数（设备状态 !=已过期、未激活）
	 */
	private Map<Long, Integer> ownedDeviceMap;

	/**
	 * 8月新指标 查询客户设备月活跃量(直属设备)
	 */
	private Map<Long, Integer> monthActiveCountMap;

	/**
	 * 8月新指标 查询客户待续费直属设备总量（当月将要停止服务的设备总量）
	 */
	private Map<Long, Integer> waitRenewalCountMap;

	/**
	 * 统计客户当月待续费设备总量（1号时的待续费设备数量）
	 */
	private Map<Long, Integer> waitRenewalMap;

	/**
	 * 客户当月月末待续费设备总量（当月最后一天的待续费设备数量）
	 */
//	private Map<Long, Integer> endOfMonthWaitRenewalMap;

	/**
	 * 统计客户当月已续费设备总量（当月1号到当前时间的续费数量）
	 */
	private Map<Long, Integer> renewalMap;

	/**
	 * 当月是否已存在客户销售统计数据
	 */
	private Map<Long, DeviceSalesStatistical> existSalesStatisticalMap;

	/**
	 * 统计类型 0 经销商用户 1普通用户
	 */
	private Integer statisticalType;


	public void clearMap () {
		lossCountMap.clear();
		notRenewalMap.clear();
//		endOfMonthWaitRenewalMap.clear();
		nextMonthExpireMap.clear();
		renewalRateMap.clear();
		notUsedIotMap.clear();
		totalDeviceMap.clear();
		ownedDeviceMap.clear();
		monthActiveCountMap.clear();
		waitRenewalCountMap.clear();
		existSalesStatisticalMap.clear();
		waitRenewalMap.clear();
		renewalMap.clear();
	}
}
