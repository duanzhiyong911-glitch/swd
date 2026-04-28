package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.pojo.profit.AccountChangeRecordsDTO;
import com.swd.ljdw.user.entity.pojo.profit.AccountChangeRecordsVO;
import com.swd.ljdw.user.entity.pojo.profit.EnterpriseAccountExt;
import com.swd.ljdw.user.entity.pojo.profit.EnterpriseAccountExtDTO;

import java.util.List;

/**
 * IEnterpriseAccountExtService : 账户扩展信息企业账号 服务接口
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
public interface IEnterpriseAccountExtService extends IService<EnterpriseAccountExt>{

	/**
	 * 将DTO转换成PO
	 *
	 * @param enterpriseAccountExtDTO DTO实体
	 * @return DTO
	 */
	EnterpriseAccountExt convert2Po(EnterpriseAccountExtDTO enterpriseAccountExtDTO);

	/**
	 * 将PO转换成DTO
	 *
	 * @param enterpriseAccountExt DTO实体
	 * @return DTO
	 */
	EnterpriseAccountExtDTO convert2DTO(EnterpriseAccountExt enterpriseAccountExt);

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return EnterpriseAccountExt 对象
	 */
	EnterpriseAccountExt selectById(Long id);

	/**
	 * 根据条件查询
	 *
	 * @param enterpriseAccountExt 对象
	 * @return EnterpriseAccountExt
	 */
	EnterpriseAccountExt selectOne(EnterpriseAccountExt enterpriseAccountExt);

	/**
	 * 根据服务商id查询
	 * @param serviceProviderId 服务商id
	 * @return
	 */
	EnterpriseAccountExtDTO selectByServiceProviderId(Long serviceProviderId);

//	/**
//	 * 插入记录
//	 *
//	 * @param enterpriseAccountExtDTO 对象
//	 * @return int
//	 */
//	int insert(EnterpriseAccountExtDTO enterpriseAccountExtDTO);
//
//	/**
//	 * 修改记录
//	 *
//	 * @param enterpriseAccountExtDTO 对象
//	 * @return int
//	 */
//	int update(EnterpriseAccountExtDTO enterpriseAccountExtDTO);

	/**
	 * 插入或修改记录
	 *
	 * @param enterpriseAccountExtDTO 对象
	 * @return int
	 */
	int insertOrUpdate(EnterpriseAccountExtDTO enterpriseAccountExtDTO);

	/**
	 * 根据服务商id获取企业账户变更记录
	 * @param accountChangeRecordsDTO 账户变更记录DTO
	 * @return
	 */
	List<AccountChangeRecordsVO> getAccountChangeRecords(AccountChangeRecordsDTO accountChangeRecordsDTO);

	/**
	 * 根据服务商id获取企业账户变更记录总数
	 * @param accountChangeRecordsDTO
	 * @return
	 */
	Long getAccountChangeRecordsCount(AccountChangeRecordsDTO accountChangeRecordsDTO);

}
