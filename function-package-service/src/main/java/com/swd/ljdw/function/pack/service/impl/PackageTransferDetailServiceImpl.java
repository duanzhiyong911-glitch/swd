package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.entity.pojo.Package.PackageTransferDetail;
import com.swd.ljdw.function.pack.mapper.core.PackageTransferDetailMapper;
import com.swd.ljdw.function.pack.service.IPackageTransferDetailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * PackageTransferDetailServiceImpl :  服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：PackageTransferDetailDTO packageTransferDetailDTO
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PackageTransferDetailServiceImpl extends ServiceImpl<PackageTransferDetailMapper, PackageTransferDetail> implements IPackageTransferDetailService {
	/**
	 * mapper接口
	 */
	private final PackageTransferDetailMapper packageTransferDetailMapper;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}



	@Override
	public PageVO<PackageTransferDetail> selectPage(int pageNo, int pageSize, PackageTransferDetail packageTransferDetail) {
		PageVO<PackageTransferDetail> pageVO = new PageVO<>();
		int offset = (pageNo - 1) * pageSize;
//		List<PackageTransferDetail> list = packageTransferDetailMapper.selectList(buildCondition(packageTransferDetail));
//		Long total = packageTransferDetailMapper.selectCount(buildCondition(packageTransferDetail));
//		pageVO.setData(list);
//		pageVO.setTotal(total);
		return pageVO;
	}
	
	@Override
	public PackageTransferDetail selectById(String id) {
		PackageTransferDetail packageTransferDetail = packageTransferDetailMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(packageTransferDetail)) {
			return packageTransferDetail;
		}
		return null;
	}
	
	@Override
	public PackageTransferDetail selectOne(PackageTransferDetail packageTransferDetail) {
		QueryWrapper<PackageTransferDetail> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(packageTransferDetail);
		PackageTransferDetail packageTransferDetailDo = packageTransferDetailMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(packageTransferDetailDo)) {
			return packageTransferDetailDo;
		}
		return null;
	}

	@Override
	public List<PackageTransferDetail> getByRecordId(String recordId) {
		//列表仅展示未过期的功能项，排序按照到期时间倒序，相同的套餐排在一起，相同的套餐以最新的到期时间参与排序
		LambdaQueryWrapper<PackageTransferDetail> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper
				.eq(PackageTransferDetail::getRecordId, recordId)
				.orderByAsc(PackageTransferDetail::getFuncId)
				.orderByDesc(PackageTransferDetail::getExpireTime);
		return packageTransferDetailMapper.selectList(queryWrapper);
	}

	@Override
	public List<PackageTransferDetail> getByRecordIdList(List<String> recordIdList) {
		//列表仅展示未过期的功能项，排序按照到期时间倒序，相同的套餐排在一起，相同的套餐以最新的到期时间参与排序
		Date now = DateTimeUtil.getUTCDate();
		LambdaQueryWrapper<PackageTransferDetail> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper
				.in(PackageTransferDetail::getRecordId, recordIdList)
				.gt(PackageTransferDetail::getExpireTime, now)
				.orderByAsc(PackageTransferDetail::getFuncName)
				.orderByDesc(PackageTransferDetail::getExpireTime);
		return packageTransferDetailMapper.selectList(queryWrapper);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteBatchIds(List<String> ids) {
		return packageTransferDetailMapper.deleteBatchIds(ids);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(PackageTransferDetail packageTransferDetail) {
		Date nowDate = DateTimeUtil.getUTCDate();
		packageTransferDetail.setId(snowflakeId());
		packageTransferDetail.setUpdateTime(nowDate);
		packageTransferDetail.setCreateTime(nowDate);
		//实体按需转换
		//PackageTransferDetail entity = BeanUtil.copyProperties(packageTransferDetail,PackageTransferDetail.class);
		return packageTransferDetailMapper.insert(packageTransferDetail);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(PackageTransferDetail packageTransferDetail) {
		if (ObjectUtil.isEmpty(packageTransferDetail)) {
			return -1;
		}
		LambdaUpdateWrapper<PackageTransferDetail> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(PackageTransferDetail::getId,packageTransferDetail.getId());
	    packageTransferDetail.setUpdateTime(DateTimeUtil.getUTCDate());
		return packageTransferDetailMapper.update(packageTransferDetail, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<PackageTransferDetail> packageTransferDetailList) {
		if (CollUtil.isNotEmpty(packageTransferDetailList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (PackageTransferDetail packageTransferDetail : packageTransferDetailList) {
				packageTransferDetail.setId(snowflakeId());
				packageTransferDetail.setCreateTime(nowDate);
				packageTransferDetail.setUpdateTime(nowDate);
			}
			saveBatch(packageTransferDetailList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<PackageTransferDetail> packageTransferDetailList) {
		if (CollUtil.isNotEmpty(packageTransferDetailList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (PackageTransferDetail packageTransferDetail : packageTransferDetailList) {
				packageTransferDetail.setUpdateTime(nowDate);
			}
			updateBatchById(packageTransferDetailList);
		}
	}
}
