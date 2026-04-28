package com.swd.ljdw.user.service;


import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfig;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigDTO;
import com.swd.ljdw.user.entity.pojo.profit.ServiceProviderDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * IProfitSharingConfigService :  服务接口
 *
 * @author : hugc
 * @version 1.0
 * @since 2023 -01-26
 */
public interface IProfitSharingConfigService {


	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return ProfitSharingConfig 对象
	 */
	ProfitSharingConfigDTO selectById(Long id);

	/**
	 * 根据服务商id查询
	 *
	 * @param serviceProviderId 服务商id
	 * @return ProfitSharingConfig 对象
	 */
	ProfitSharingConfigDTO selectByServiceProviderId(Long serviceProviderId);

	/**
	 * 查询配置列表，1.8.9 中，存在有多条不同类型的配置
	 *
	 * @param serviceProviderId the service provider id
	 * @return the list
	 */
//	List<ProfitSharingConfigDTO> selectConfigsByServiceProviderId(Long serviceProviderId);
//
//	List<ProfitSharingConfigDTO> selectConfigsByServiceProviderIds(List<Long> serviceProviderIds);

	/**
	 * 批量删除
	 *
	 * @param ids 主键id列表
	 */
	void deleteBatchIds(List<Long> ids);

	/**
	 * Delete by service provider ids.
	 *
	 * @param ids the ids
	 */
	void deleteByServiceProviderIds(List<Long> ids);

	/**
	 * 插入记录
	 *
	 * @param profitSharingConfig 对象
	 * @return int int
	 */
	int insert(ProfitSharingConfig profitSharingConfig);

	/**
	 * 修改记录
	 *
	 * @param profitSharingConfig 对象
	 * @return int int
	 */
	int update(ProfitSharingConfig profitSharingConfig);

	/**
	 * 批量插入
	 *
	 * @param profitSharingConfigList 对象列表
	 */
	void insertBatch(List<ProfitSharingConfig> profitSharingConfigList);

	/**
	 * 根据imei 获取分账配置信息
	 *
	 * @param imei imei
	 * @return 分账配置信息 config by imei
	 */
//	List<ProfitSharingConfigDTO> getConfigByImei(String imei);

	/**
	 * 默认分账配置信息：平台
	 *
	 * @return the profit sharing config dto
	 */
	ProfitSharingConfigDTO buildDefaultConfig();

	/**
	 * Select config by bis user ids list.
	 *
	 * @param bisUserIds the bis user ids
	 * @return the list
	 */
	List<ProfitSharingConfigDTO> selectConfigByBisUserIds(List<Long> bisUserIds);

	void updateProportion(BigDecimal proportion, ServiceProviderDTO serviceProvider, Integer packClassify);

	List<ProfitSharingConfigDTO> selectConfigByBisEntIds(List<Long> voEntIds);

	/**
	 * 查询配置列表，1.8.9 中，存在有多条不同类型的配置
	 *
	 * @param serviceProviderId the service provider id
	 * @return the list
	 */
	List<ProfitSharingConfigDTO> selectConfigsByServiceProviderId(Long serviceProviderId);

	List<ProfitSharingConfigDTO> selectConfigsByServiceProviderIdSaas(Long entId);

	List<ProfitSharingConfigDTO> selectConfigsByServiceProviderIds(List<Long> ids);

	List<ProfitSharingConfigDTO> selectConfigsByServiceProviderIdsSaas(List<Long> ids);

}
