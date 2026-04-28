package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.function.pack.entity.pojo.Package.PackageTransferRecord;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordExcelDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordListDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordQueryDTO;

import java.util.List;

/**
 * IPackageTransferRecordService :  服务接口
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
public interface IPackageTransferRecordService extends IService<PackageTransferRecord>{


	/**
	 * 分页查询，这里传输的实体时po，根据需要自行修改
	 *

	 * @param packageTransferRecordQueryDTO 实例类
	 * @return page
	 */
	PageVO<PackageTransferRecordListDTO> selectPage(PackageTransferRecordQueryDTO packageTransferRecordQueryDTO);



	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return PackageTransferRecord 对象
	 */
	PackageTransferRecord selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param packageTransferRecord 对象
	 * @return PackageTransferRecord
	 */
	PackageTransferRecord selectOne(PackageTransferRecord packageTransferRecord);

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
	 * @param packageTransferRecord 对象
	 * @return int
	 */
	int insert(PackageTransferRecord packageTransferRecord);

	/**
	 * 修改记录
	 *
	 * @param packageTransferRecord 对象
	 * @return int
	 */
	int update(PackageTransferRecord packageTransferRecord);

	/**
	 * 批量插入
	 *
	 * @param packageTransferRecordList 对象列表
	 *
	 */
	void insertBatch(List<PackageTransferRecord> packageTransferRecordList);

	/**
	 * 批量更新
	 *
	 * @param packageTransferRecordList 对象列表
	 *
	 */
	void updateBatch(List<PackageTransferRecord> packageTransferRecordList);

	/**
	 * 导出转移记录列表
	 * @param queryDTO
	 * @return
	 */
	List<PackageTransferRecordExcelDTO> listExport(PackageTransferRecordQueryDTO queryDTO);

	/**
	 * 查询设备是否被转移过
	 * @param carId
	 * @return
	 */
	List<PackageTransferRecord> selectTransferedRecord(Long carId);
}
