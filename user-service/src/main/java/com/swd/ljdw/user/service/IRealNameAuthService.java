package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.pojo.profit.*;

import java.util.List;

/**
 * IRealNameAuthService : 实名认证表 服务接口
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
public interface IRealNameAuthService extends IService<RealNameAuth>{

	/**
	 * 将DTO转换成PO
	 *
	 * @param realNameAuthDTO DTO实体
	 * @return DTO
	 */
	RealNameAuth convert2Po(RealNameAuthDTO realNameAuthDTO);

	/**
	 * 将DTO列表转换成PO列表
	 *
	 * @param realNameAuthDTOList DTO实体列表
	 * @return List
	 */
	List<RealNameAuth> convert2PoList(List<RealNameAuthDTO> realNameAuthDTOList);

	/**
	 * 将PO转换成DTO
	 *
	 * @param realNameAuth DTO实体
	 * @return DTO
	 */
	RealNameAuthDTO convert2DTO(RealNameAuth realNameAuth);

	/**
	 * 将PO列表转换成DTO列表
	 *
	 * @param realNameAuthList DTO实体列表
	 * @return List
	 */
	List<RealNameAuthDTO> convert2DTOList(List<RealNameAuth> realNameAuthList);

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return RealNameAuth 对象
	 */
	RealNameAuth selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param realNameAuth 对象
	 * @return RealNameAuth
	 */
	RealNameAuth selectOne(RealNameAuth realNameAuth);

	/**
	 * 根据服务商id查询企业实名、个人实名最新的一条数据，共2条数据
	 * @param serviceProviderId 服务商id
	 * @return
	 */
	List<RealNameAuth> listByServiceProviderId(Long serviceProviderId);

	/**
	 * 根据服务商id和认证类型查询
	 * @param serviceProviderId
	 * @param type 类型 0.个人认证 1.企业认证
	 * @return
	 */
	RealNameAuth getByServiceProviderIdAndType(Long serviceProviderId, Integer type);

	/**
	 * 插入记录
	 *
	 * @param realNameAuthDto 对象
	 * @return RealNameAuthVO
	 */
	RealNameAuthVO insert(RealNameAuthDTO realNameAuthDto);

	/**
	 * 修改记录
	 *
	 * @param realNameAuthPhoneDTO 对象
	 * @return int
	 */
	int update(RealNameAuthPhoneDTO realNameAuthPhoneDTO);

	/**
	 * 个人实名审核后更新实名表状态
	 * @param serviceProviderId
	 * @param auditResult
	 * @return
	 */
	int updateAfterAudit(Long serviceProviderId, Integer auditResult);

	/**
	 * 获取实名表所有已经实名的数据
	 * @param serviceIds
	 * @return
	 */
    List<RealNameAuth> listAuthedByServiceProviderIds(List<Long> serviceIds);
}
