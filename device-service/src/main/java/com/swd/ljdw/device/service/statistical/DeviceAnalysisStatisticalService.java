package com.swd.ljdw.device.service.statistical;

import cn.hutool.core.date.DateTime;
import com.swd.ljdw.device.entity.dto.SummaryDeviceCountDto;
import com.swd.ljdw.device.entity.dto.SummaryUserLossCountDto;
import com.swd.ljdw.device.entity.dto.SummaryUserWaitRenewalDto;
import com.swd.ljdw.device.entity.po.statistical.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @description: 设备统计信息服务
 * @author: yanliang
 * @create: 2025-05-21 11:22
 **/
public interface DeviceAnalysisStatisticalService {

	/**
	 * 统计自然月内新导入的设备
	 * @param monthStartTime 自然月开始时间 yyyy-MM-dd HH:mm:ss
	 * @param monthEndTime 自然月结束时间 yyyy-MM-dd HH:mm:ss
	 * @return 新导入的设备数
	 */
	Integer summaryNewImportDevice (String monthStartTime, String monthEndTime);

	List<Long> summaryNewImportCarIds (String currentMonthBeginTime, String currentMonthEndTime);

	/**
	 * 按时间范围统计活跃的设备
	 * @param startTime 开始时间 yyyy-MM-dd HH:mm:ss
	 * @param endTime 结束时间 yyyy-MM-dd HH:mm:ss
	 * @return 自然月活跃的设备数
	 */
	Integer summaryActiveDevice (String startTime, String endTime);

	/**
	 * 统计设备流失量 上个月有上线，当月没有上线的设备总
	 *
	 * @param currentMonthBeginTime 当月开始时间
	 * @param currentMonthEndTime   当月结束时间
	 * @param lastMonthBeginTime    上个月开始时间
	 * @param lastMonthEndTime      上个月结束时间
	 * @return 设备流失量
	 */
	Integer summaryLossCountDevice (String currentMonthBeginTime, String currentMonthEndTime, String lastMonthBeginTime, String lastMonthEndTime);

	/**
	 * 按客户维度统计设备流失量 上个月有上线，当月没有上线的设备总
	 * @param entIds 客户企业id
	 * @param currentMonthBeginTime 当月开始时间
	 * @param currentMonthEndTime   当月结束时间
	 * @param lastMonthBeginTime    上个月开始时间
	 * @param lastMonthEndTime      上个月结束时间
	 * @return 设备流失量
	 */
	List<SummaryUserLossCountDto> summaryLossCountDeviceByEntIds (List<Long> entIds, String currentMonthBeginTime, String currentMonthEndTime, String lastMonthBeginTime, String lastMonthEndTime);

	/**
	 * 获取当月统计指标数据
	 * @param currentMonthBeginDate 当月日期
	 * @return 当月统计指标数据
	 */
	DeviceMonthAnalysisStatistical getMonthAnalysisStatistical (DateTime currentMonthBeginDate);

	/**
	 * 获取用户本月 待续费设备量
	 * @param ids 客户id
	 * @param beginOfMonth 本月开始时间 1号
	 * @return 待续费设备量
	 */
	List<SummaryUserWaitRenewalDto> getUserWaitRenewal (List<Long> ids, String beginOfMonth);

	/**
	 * 保存统计数据
	 */
	void saveMauAnalysisStatisticalData (DeviceMonthAnalysisStatistical monthAnalysisStatistical);

	/**
	 * 获取当月待续费设备总量
	 * @param currentMonthBeginTime 当月开始时间
	 * @param currentMonthEndTime   当月结束时间
	 * @return 当月待续费设备总量
	 */
	Integer summaryWaitRenewalCount (String currentMonthBeginTime, String currentMonthEndTime);

	/**
	 * 获取每个客户待续费设备数
	 */
	List<SummaryUserWaitRenewalDto> summaryUserWaitRenewalCount (List<Long> entIds, String currentMonthBeginTime, String currentMonthEndTime);

	/**
	 * 保存待续费设备数量
	 */
	void saveWaitRenewalStatistical (DeviceMonthAnalysisStatistical statistical);

	/**
	 * 保存日活跃设备统计
	 */
	void saveDauAnalysisStatistical (DeviceDayActiveStatistical dayActiveStatistical);

	/**
	 * 保存周活跃设备统计
	 */
	void saveWeekActiveStatistical (DeviceWeekActiveStatistical weekActiveStatistical);

	/**
	 * 批量保存用户待续费数据
	 */
	void batchSaveUserWaitRenewalStatistical (List<DeviceWaitRenewalStatistical> waitRenewalStatistical);

	/**
	 * 批量保存销售客户设备统计数据
	 */
	void batchSaveSalesDeviceStatistical (List<DeviceSalesStatistical> salesStatisticalList);

	/**
	 * 根据统计日期获取设备日活跃数据
	 *
	 * @param statisticalDate 统计日期
	 * @return 设备日活跃数据
	 */
	DeviceDayActiveStatistical getDuaStatisticalByDay (Date statisticalDate);

	/**
	 * 根据统计日期以及第几周 获取周活跃设备数据
	 * @param weekCount 第几周
	 * @param statisticalDate 统计时间
	 * @return
	 */
	DeviceWeekActiveStatistical getWauStatistical (int weekCount, Date statisticalDate);

	/**
	 * 根据统计日期获取设备月活跃数据
	 * @param statisticalDate 统计日期
	 * @return 设备月活跃数据
	 */
	DeviceMonthAnalysisStatistical getMonthStatistical (Date statisticalDate);

	/**
	 * 获取用户已入库设备待续费数据
	 * @param entIds 客户id
	 * @param statisticalDate 统计日期
	 * @return 用户已入库设备待续费数据
	 */
	List<DeviceWaitRenewalStatistical> getWaitRenewalStatisticalList (List<Long> entIds, Date statisticalDate);

	/**
	 * 获取客户当月已经存在的销售统计数据
	 * @param entIds         客户id
	 * @param statisticalDate 统计日期
	 * @param statisticalType 统计类型   0经销商 1普通用户
	 * @return 客户销售统计数据
	 */
	List<DeviceSalesStatistical> getExistStatistical (List<Long> entIds, DateTime statisticalDate,Integer statisticalType);


	List<DeviceSalesStatistical> getDeviceSalesStatisticalList();
	List<DeviceWaitRenewalStatistical> getUserWaitRenewal();

	List<Long> summaryLossCarIds (String currentMonthBeginTime, String currentMonthEndTime, String twoMonthsAgoStartTime, String twoMonthsAgoEndTime);

	void saveCarIdsArchive (List<Long> carIds, Date statisticalDate, Integer statisticalType);

	List<String> getCarIccIdsByLastOnlineTime (String currentMonthBeginTime, String currentMonthEndTime, String twoMonthsAgoEndTime, Long entId);

	/**
	 * 获取设备归档数据
	 *
	 * @param statisticalDate         统计日期
	 * @param activeCarIdsArchiveType 激活设备类型
	 */
	List<Long> getDeviceMonthlyStatisticalArchiveByType (Date statisticalDate, Integer activeCarIdsArchiveType);

	/**
	 * 这批cardIds的设备中 在时间nextMonthBeginTime 到 nextMonthEndTime 内至少上线过一次的设备的数量
	 * @param retentionCarIds 这批cardIds的设备
	 * @param beginTime 时间范围开始时间
	 * @param beginTime 时间范围结束时间
	 * @return
	 */
	int countDeviceOnlineByTimeRange (List<Long> retentionCarIds, String beginTime, String endTime);

	/**
	 * 批量保存或者更新设备留存率统计数据
	 * @param rateStatisticalList 设备留存率统计数据列表
	 */
	void saveOrUpdateRetentionRates (List<DeviceRetentionRateStatistical> rateStatisticalList);

	/**
	 * 批量保存或者更新召回统计数据
	 * @param recallStatisticalList 召回统计数据列表
	 */
	void saveOrUpdateRecallStatistical (List<DeviceRecallStatistical> recallStatisticalList);

	/**
	 * 客户设备总数(包含下级，设备 !=已过期、未激活)
	 * @param queryIds 客户id列表
	 * @return 客户设备总数
	 */
	Integer summaryTotalDevice (List<Long> queryIds);

	/**
	 * 客户直属设备数（设备状态 !=已过期、未激活）
	 * @param entIds 客户id列表
	 * @return 客户直属设备数
	 */
	List<SummaryDeviceCountDto> summaryOwnedDevice (List<Long> entIds);

	/**
	 * 客户设备月活跃量(直属设备)
	 * @param entIds 客户id列表
	 * @return 客户设备月活跃量
	 */
	List<SummaryDeviceCountDto> summaryMonthActiveCount (List<Long> entIds, String currentMonthBeginTime, String currentMonthEndTime);

	/**
	 * 客户下个月设备预测到期量（预计下个月将要停止服务的设备总量）
	 * @param entIds 客户id列表
	 * @param nextMonthBeginTime 下个月开始时间
	 * @param nextMonthEndTime 下个月结束时间
	 * @return 客户下个月设备预测到期量
	 */
	List<SummaryDeviceCountDto> summaryNextMonthExpireCount (List<Long> entIds, String nextMonthBeginTime, String nextMonthEndTime);

	/**
	 * 获取客户当月月末待续费设备总量（当月最后一天的待续费设备数量）
	 * @param entIds 客户id列表
	 * @param currentMonthBeginTime 当月开始时间
	 * @param currentMonthEndTime 当月结束时间
	 * @return 客户当月月末待续费设备总量
	 */
	List<SummaryUserWaitRenewalDto> getUserEndOfMonthWaitRenewal (List<Long> entIds, String currentMonthBeginTime, String currentMonthEndTime);

	/**
	 * 获取客户当月待续费设备列表
	 * @param currentMonthBeginTime 当月开始时间
	 * @param currentMonthEndTime 当月结束时间
	 * @return 客户当月待续费设备列表
	 */
	List<String> listWaitRenewalDevice (String currentMonthBeginTime, String currentMonthEndTime);

	/**
	 * 获取客户当月待续费设备详情列表
	 * @param beginOfMonth 当月开始时间
	 * @return 客户当月待续费设备详情列表
	 */
	List<String> listWaitRenewalDeviceDetail (DateTime beginOfMonth);

	/**
	 * 保存待续费设备详情列表
	 * @param waitRenewalDetailList 待续费设备详情列表
	 */
	void saveWaitRenewalDetail (List<DeviceWaitRenewalDetail> waitRenewalDetailList);

	/**
	 * 获取客户当月待续费设备详情列表
	 * @param batchEntIds 客户id列表
	 * @param currentMonthBeginTime 当月开始时间
	 * @param currentMonthEndTime 当月结束时间
	 * @return 客户当月待续费设备详情列表
	 */
	List<SummaryUserWaitRenewalDto> listWaitRenewalDeviceByEntIds (List<Long> batchEntIds, String currentMonthBeginTime, String currentMonthEndTime);

	/**
	 * 获取客户当月待续费设备详情列表
	 * @param batchEntIds 客户id列表
	 * @param beginOfMonth 当月开始时间
	 * @return 客户当月待续费设备详情列表
	 */
	List<DeviceWaitRenewalDetail> listWaitRenewalDeviceDetailByEntIds (List<Long> batchEntIds, DateTime beginOfMonth);
}
