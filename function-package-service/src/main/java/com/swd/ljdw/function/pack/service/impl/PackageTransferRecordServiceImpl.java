package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.entity.pojo.Package.PackageTransferRecord;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordExcelDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordListDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordQueryDTO;
import com.swd.ljdw.function.pack.mapper.core.PackageTransferRecordMapper;
import com.swd.ljdw.function.pack.service.IPackageTransferDetailService;
import com.swd.ljdw.function.pack.service.IPackageTransferRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * PackageTransferRecordServiceImpl :  服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：PackageTransferRecordDTO packageTransferRecordDTO
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PackageTransferRecordServiceImpl extends ServiceImpl<PackageTransferRecordMapper,PackageTransferRecord> implements IPackageTransferRecordService {
	/**
	 * mapper接口
	 */
	private final PackageTransferRecordMapper packageTransferRecordMapper;

	@Autowired
	private IPackageTransferDetailService iPackageTransferDetailService;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}


	@Override
	public PageVO<PackageTransferRecordListDTO> selectPage(PackageTransferRecordQueryDTO queryDTO) {
		// 构造分页
		Page<PackageTransferRecord> page = new Page<>(queryDTO.getPageIndex(),queryDTO.getPageSize());
		// 构造查询条件
		LambdaQueryWrapper<PackageTransferRecord> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(CharSequenceUtil.isNotBlank(queryDTO.getOldImei()),
						PackageTransferRecord::getOldImei, queryDTO.getOldImei())
				.eq(CharSequenceUtil.isNotBlank(queryDTO.getNewImei()),
						PackageTransferRecord::getNewImei, queryDTO.getNewImei())
				.eq(CharSequenceUtil.isNotBlank(queryDTO.getOperateAccount()),
						PackageTransferRecord::getOperateAccount, queryDTO.getOperateAccount())
				.between(CharSequenceUtil.isNotBlank(queryDTO.getStartTime()) && CharSequenceUtil.isNotBlank(queryDTO.getEndTime()),
						PackageTransferRecord::getCreateTime, queryDTO.getStartTime(), queryDTO.getEndTime())
				.eq(PackageTransferRecord::getDeleted, 0)
				.orderByDesc(PackageTransferRecord::getCreateTime);
		// 查询 client_package_transfer_record表
		Page<PackageTransferRecord> recordPage = packageTransferRecordMapper.selectPage(page, queryWrapper);
		// 获取列表数据
		List<PackageTransferRecord> records = recordPage.getRecords();
		// 类型转换
		List<PackageTransferRecordListDTO> list = BeanUtil.copyToList(records, PackageTransferRecordListDTO.class);
		// 封装数据
		PageVO<PackageTransferRecordListDTO> pageVO = new PageVO<>();
		pageVO.setData(list);
		pageVO.setTotal(recordPage.getTotal());
		return pageVO;
	}
	
	@Override
	public PackageTransferRecord selectById(String id) {
		PackageTransferRecord packageTransferRecord = packageTransferRecordMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(packageTransferRecord)) {
			return packageTransferRecord;
		}
		return null;
	}
	
	@Override
	public PackageTransferRecord selectOne(PackageTransferRecord packageTransferRecord) {
		QueryWrapper<PackageTransferRecord> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(packageTransferRecord);
		PackageTransferRecord packageTransferRecordDo = packageTransferRecordMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(packageTransferRecordDo)) {
			return packageTransferRecordDo;
		}
		return null;
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteBatchIds(List<String> ids) {
		return packageTransferRecordMapper.deleteBatchIds(ids);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(PackageTransferRecord packageTransferRecord) {
		Date nowDate = DateTimeUtil.getUTCDate();
		packageTransferRecord.setId(snowflakeId());
		packageTransferRecord.setUpdateTime(nowDate);
		packageTransferRecord.setCreateTime(nowDate);
		//实体按需转换
		//PackageTransferRecord entity = BeanUtil.copyProperties(packageTransferRecord,PackageTransferRecord.class);
		return packageTransferRecordMapper.insert(packageTransferRecord);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(PackageTransferRecord packageTransferRecord) {
		if (ObjectUtil.isEmpty(packageTransferRecord)) {
			return -1;
		}
		LambdaUpdateWrapper<PackageTransferRecord> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(PackageTransferRecord::getId,packageTransferRecord.getId());
	    packageTransferRecord.setUpdateTime(DateTimeUtil.getUTCDate());
		return packageTransferRecordMapper.update(packageTransferRecord, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<PackageTransferRecord> packageTransferRecordList) {
		if (CollUtil.isNotEmpty(packageTransferRecordList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (PackageTransferRecord packageTransferRecord : packageTransferRecordList) {
				packageTransferRecord.setId(snowflakeId());
				packageTransferRecord.setCreateTime(nowDate);
				packageTransferRecord.setUpdateTime(nowDate);
			}
			saveBatch(packageTransferRecordList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<PackageTransferRecord> packageTransferRecordList) {
		if (CollUtil.isNotEmpty(packageTransferRecordList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (PackageTransferRecord packageTransferRecord : packageTransferRecordList) {
				packageTransferRecord.setUpdateTime(nowDate);
			}
			updateBatchById(packageTransferRecordList);
		}
	}

	@Override
	public List<PackageTransferRecordExcelDTO> listExport(PackageTransferRecordQueryDTO queryDTO) {
		return packageTransferRecordMapper.selectRecordList(queryDTO);
	}

	@Override
	public List<PackageTransferRecord> selectTransferedRecord(Long carId) {
		LambdaQueryWrapper<PackageTransferRecord> query = Wrappers.lambdaQuery(PackageTransferRecord.class)
				.eq(PackageTransferRecord::getNewCarId, carId);
		return packageTransferRecordMapper.selectList(query);
	}
}
