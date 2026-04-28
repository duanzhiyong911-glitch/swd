package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.function.pack.entity.pojo.Package.PackageTransferDetail;

import java.util.List;

/**
 * IPackageTransferDetailService :  服务接口
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
public interface IPackageTransferDetailService extends IService<PackageTransferDetail>{


	/**
	 * 分页查询，这里传输的实体时po，根据需要自行修改
	 *
	 * @param pageNo        页码
	 * @param pageSize      行数
	 * @param packageTransferDetail 实例类
	 * @return page
	 */
	PageVO<PackageTransferDetail> selectPage(int pageNo, int pageSize, PackageTransferDetail packageTransferDetail);

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return PackageTransferDetail 对象
	 */
	PackageTransferDetail selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param packageTransferDetail 对象
	 * @return PackageTransferDetail
	 */
	PackageTransferDetail selectOne(PackageTransferDetail packageTransferDetail);

	/**
	 * 根据记录id查询
	 *
	 * @param recordId 主键id
	 * @return PackageTransferDetail 对象
	 */
	List<PackageTransferDetail> getByRecordId(String recordId);

	/**
	 * 根据记录id列表查询
	 *
	 * @param recordIdList 记录id列表
	 * @return PackageTransferDetail 对象
	 */
	List<PackageTransferDetail> getByRecordIdList(List<String> recordIdList);

	/**
	 * 批量删除
	 *
	 * @param ids 主键id列表
	 * @return int
	 */
	int deleteBatchIds(List<String> ids);

	/**
	 * 插入记录
	 *
	 * @param packageTransferDetail 对象
	 * @return int
	 */
	int insert(PackageTransferDetail packageTransferDetail);

	/**
	 * 修改记录
	 *
	 * @param packageTransferDetail 对象
	 * @return int
	 */
	int update(PackageTransferDetail packageTransferDetail);

	/**
	 * 批量插入
	 *
	 * @param packageTransferDetailList 对象列表
	 *
	 */
	void insertBatch(List<PackageTransferDetail> packageTransferDetailList);

	/**
	 * 批量更新
	 *
	 * @param packageTransferDetailList 对象列表
	 *
	 */
	void updateBatch(List<PackageTransferDetail> packageTransferDetailList);

}
