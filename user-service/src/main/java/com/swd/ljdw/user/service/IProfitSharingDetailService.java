package com.swd.ljdw.user.service;


import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.user.entity.pojo.profit.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * IProfitSharingDetailService :  服务接口
 *
 * @author icxxo
 * @version 1.0
 * @since 2023-01-26
 */
public interface IProfitSharingDetailService {


	/**
	 * 分页查询，这里传输的实体时po，根据需要自行修改
	 *
	 * @param offset			每页起始
	 * @param pageSize          每页数量
	 * @param profitProviderId  获利服务商id
	 * @param profitSharingId   分账id
	 * @param orderId           充值订单id
	 * @param imei              设备号
	 * @param beginTime         开始时间
	 * @param endTime           结束时间
	 * @param payParentId		充值服务商id
	 * @param currency          币种
	 * @return page
	 */
	PageVO<ProfitSharingDetailDTO> selectPage(int offset, int pageSize, Long profitProviderId, Long profitSharingId, String orderId, String imei, Date beginTime, Date endTime, Long payParentId, String currency);

	/**
	 * 查询分账总额
	 * @param profitProviderId  获利服务商id
	 * @param profitSharingId   分账id
	 * @param orderId           充值订单id
	 * @param imei              设备号
	 * @param beginTime         开始时间
	 * @param endTime           结束时间
	 * @param payParentId		充值服务商id
	 * @param currency          币种
	 * @return sum
	 */
	List<OrderSumAmountVO> sumProfitSharingDetailAmount(Long profitProviderId, Long profitSharingId, String orderId, String imei, Date beginTime, Date endTime, Long payParentId, String currency);



	/**
	 * 根据条件查询分账详情
	 * @param profitProviderId  获利服务商id
	 * @param profitSharingId   分账id
	 * @param orderId           充值订单id
	 * @param imei              设备号
	 * @param beginTime         开始时间
	 * @param endTime           结束时间
	 * @param payParentId		充值服务商id
	 * @param currency          币种
	 * @return
	 */
	List<ProfitSharingDetailDTO> selectList(Long profitProviderId, Long profitSharingId, String orderId, Date beginTime, Date endTime, String imei, Long payParentId, String currency);

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return ProfitSharingDetail 对象
	 */
	ProfitSharingDetailDTO selectById(Long id);

	/**
	 * 批量删除
	 *
	 * @param ids 主键id列表
	 * @return int
	 */
	void deleteBatchIds(List<Long> ids);

	/**
	 * 插入记录
	 *
	 * @param profitSharingDetail 对象
	 * @return int
	 */
	int insert(ProfitSharingDetail profitSharingDetail);

	/**
	 * 批量插入
	 *
	 * @param profitSharingDetailList 对象列表
	 */
	void insertBatch(List<ProfitSharingDetail> profitSharingDetailList);


	/**
	 * 产生并保存分账详单
     * @param profitConfig  分账配置信息
     * @param orderId       订单id
     * @param imei          设备号
     * @param totalAmount   分账总额
     * @param currency        币种
     * @return
     */
	ProfitSharingDetail generateAndSaveOne(ProfitSharingConfigDTO profitConfig, Long orderId, String busTradeNo, String imei, BigDecimal totalAmount, String currency, Long driverProviderId, String driverProviderName );

	/**
	 * 批量产生并保存分账详单
	 * @param serviceProviderProfitDOs    服务商分账信息
	 * @param orderId                   订单id
	 * @param imei                      设备imei号
	 * @param totalAmount                分账总额
	 * @return
	 */
	List<ProfitSharingDetail> generateAndSaveBatch(List<ServiceProviderProfitDO> serviceProviderProfitDOs, Long orderId, String busTradeNo, String imei, BigDecimal totalAmount, Long driverProviderId, String driverProviderName);

	/**
	 * 校验订单号是否完成了分账
	 * @param orderId	订单号
	 * @return TRUE or FALSE
	 */
	boolean checkOrderProfit(Long orderId);
}
