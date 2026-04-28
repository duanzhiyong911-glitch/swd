package com.swd.ljdw.user.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.user.entity.pojo.profit.AccountBalanceVO;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfo;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfoDTO;
import com.swd.ljdw.user.entity.pojo.profit.ServiceProviderProfitDO;
import com.swd.ljdw.user.enums.AccountTypeEnum;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * IAccountInfoService : 账号信息表 服务接口
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
public interface IAccountInfoService extends IService<AccountInfo> {


	List<AccountInfoDTO> selectAccountByServiceProviderId(long serviceProviderId);

    List<AccountInfoDTO> selectAccountByServiceProviderId(long entId, String currency);

    /**
	 * 分页查询，这里传输的实体时po，根据需要自行修改
	 *
	 * @param pageNo        页码
	 * @param pageSize      行数
	 * @param accountInfo 实例类
	 * @return page
	 */
	PageVO<AccountInfoDTO> selectPage(int pageNo, int pageSize, AccountInfo accountInfo);

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return AccountInfo 对象
	 */
	@Deprecated
	AccountInfoDTO selectById(Long id);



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
	 * @param accountInfo 对象
	 * @return int
	 */
	@Deprecated
	int insert(AccountInfo accountInfo);

	/**
	 * 修改记录
	 *
	 * @param accountInfo 对象
	 * @return int
	 */
	@Deprecated
	int update(AccountInfo accountInfo);

	/**
	 * 批量插入
	 *
	 * @param accountInfoList 对象列表
	 *
	 */
	@Deprecated
	void insertBatch(List<AccountInfo> accountInfoList);

	/**
	 * 根据币种查询服务商的账号余额
	 * @param serviceProviderIds 服务商id列表
	 * @param currency 币种
	 * @return BigDecimal
	 */
	List<AccountBalanceVO> selectBalanceSum(List<Long> serviceProviderIds, String currency);

	/**
	 * 获取企业的分账账户
	 * @param entId	      企业id
	 * @param currency	  币种
	 * @param accountType 账户类型
	 * @return AccountInfoDTO
	 */
	AccountInfoDTO selectProfitAccount(Long entId, String currency, AccountTypeEnum accountType);

	/**
	 * 给指定账户加钱
	 * @param accountInfo	账户信息
	 * @param amount		加钱金额
	 * @return 影响行数
	 */
	int addBalance(AccountInfoDTO accountInfo, BigDecimal amount);

	/**
	 * 批量获取服务商的分账账户
	 * @param serviceProviderIds	服务商id
	 * @param currency				币种
	 * @param accountTypeAvailable	账户类型
	 */
	List<AccountInfoDTO> selectProfitAccountBatch(Collection<Long> serviceProviderIds, String currency, AccountTypeEnum accountTypeAvailable);

	/**
	 * 批量给账户加钱
	 * @param serviceProviderProfitDOs	账户信息
	 * @return	影响行数
	 */
	int addBalanceBatch(List<ServiceProviderProfitDO> serviceProviderProfitDOs);


	/**
	 * 给指定账户扣钱
	 * @param accountInfo
	 * @param amount
	 * @return
	 */
	int subBalance(Long accountId, BigDecimal amount);

	/**
	 * 查询余额总计-所有服务商账户余额之和
	 * @param currency 币种
	 * @return
	 */
	BigDecimal countTotalBalance(String currency);

	/**
	 * 获取冻结资金账号
	 * @param serviceProviderId
	 * @param currency
	 * @return
	 */
	AccountInfoDTO getFreezeAccount(Long serviceProviderId, String currency);

	boolean isNotEmpty(Long entId);
}
