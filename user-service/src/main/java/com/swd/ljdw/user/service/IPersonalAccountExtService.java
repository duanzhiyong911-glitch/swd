package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.pojo.profit.AccountChangeRecordsDTO;
import com.swd.ljdw.user.entity.pojo.profit.AccountChangeRecordsVO;
import com.swd.ljdw.user.entity.pojo.profit.PersonalAccountExt;
import com.swd.ljdw.user.entity.pojo.profit.PersonalAccountExtDTO;

import java.util.List;

/**
 * IPersonalAccountExtService : 账号信息扩展个人账号 服务接口
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
public interface IPersonalAccountExtService extends IService<PersonalAccountExt>{

	/**
	 * 将DTO转换成PO
	 *
	 * @param personalAccountExtDTO DTO实体
	 * @return DTO
	 */
	PersonalAccountExt convert2Po(PersonalAccountExtDTO personalAccountExtDTO);

	/**
	 * 将DTO列表转换成PO列表
	 *
	 * @param personalAccountExtDTOList DTO实体列表
	 * @return List
	 */
	List<PersonalAccountExt> convert2PoList(List<PersonalAccountExtDTO> personalAccountExtDTOList);

	/**
	 * 将PO转换成DTO
	 *
	 * @param personalAccountExt DTO实体
	 * @return DTO
	 */
	PersonalAccountExtDTO convert2DTO(PersonalAccountExt personalAccountExt);

	/**
	 * 将PO列表转换成DTO列表
	 *
	 * @param personalAccountExtList DTO实体列表
	 * @return List
	 */
	List<PersonalAccountExtDTO> convert2DTOList(List<PersonalAccountExt> personalAccountExtList);

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return PersonalAccountExt 对象
	 */
	PersonalAccountExtDTO selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param personalAccountExt 对象
	 * @return PersonalAccountExt
	 */
	PersonalAccountExt selectOne(PersonalAccountExt personalAccountExt);

	/**
	 * 根据服务商id查询
	 * @param serviceProviderId 服务商id
	 * @return
	 */
	PersonalAccountExtDTO selectByServiceProviderId(Long serviceProviderId);


//	/**
//	 * 新增记录
//	 *
//	 * @param personalAccountExtDTO 对象
//	 * @return int
//	 */
//	int insert(PersonalAccountExtDTO personalAccountExtDTO);
//
//	/**
//	 * 修改记录
//	 *
//	 * @param personalAccountExtDTO 对象
//	 * @return int
//	 */
//	int update(PersonalAccountExtDTO personalAccountExtDTO);

	/**
	 * 新增或修改记录
	 *
	 * @param personalAccountExtDTO 对象
	 * @return int
	 */
	int insertOrUpdate(PersonalAccountExtDTO personalAccountExtDTO);

	/**
	 * 根据服务商id获取个人账户变更记录
	 * @param accountChangeRecordsDTO 账户变更记录DTO
	 * @return
	 */
	List<AccountChangeRecordsVO> getAccountChangeRecords(AccountChangeRecordsDTO accountChangeRecordsDTO);

	/**
	 * 根据服务商id获取个人账户变更记录总数
	 * @param accountChangeRecordsDTO
	 * @return
	 */
	Long getAccountChangeRecordsCount(AccountChangeRecordsDTO accountChangeRecordsDTO);

}
