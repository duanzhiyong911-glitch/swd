package com.swd.ljdw.device.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetail;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetailDTO;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetailReqDTO;
import com.swd.ljdw.device.mapper.core.MaintainDeviceDetailMapper;
import com.swd.ljdw.device.service.IMaintainDeviceDetailService;
import com.swd.ljdw.device.util.ListUtils;
import com.swd.ljdw.device.util.LogUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * MaintainDeviceDetailServiceImpl : 运维-设备详情 服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：MaintainDeviceDetailDTO maintainDeviceDetailDTO
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaintainDeviceDetailServiceImpl extends ServiceImpl<MaintainDeviceDetailMapper, MaintainDeviceDetail> implements IMaintainDeviceDetailService {

	private static final Integer MAX_INSERT_COUNT = 200;

	/**
	 * mapper接口
	 */
	private final MaintainDeviceDetailMapper maintainDeviceDetailMapper;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}

	/**
	* 动态组成查询条件
	*
	* @param maintainDeviceDetail 传输实例类
	* @return the lambda query wrapper
	*/
	private LambdaQueryWrapper<MaintainDeviceDetail> buildCondition(MaintainDeviceDetail maintainDeviceDetail) {
		LambdaQueryWrapper<MaintainDeviceDetail> wrapper = new LambdaQueryWrapper<>();
		//其他类型用等于
		if (maintainDeviceDetail.getOrderStatus()!= null) {
			wrapper.eq(MaintainDeviceDetail::getOrderStatus,maintainDeviceDetail.getOrderStatus());
		}
		//默认按创建时间降序
		wrapper.orderByDesc(MaintainDeviceDetail::getUpdateTime);
		return wrapper;
	}

	@Override
	public PageVO<MaintainDeviceDetailDTO> selectPage(MaintainDeviceDetailReqDTO dto) {
		PageVO<MaintainDeviceDetailDTO> pageVO = new PageVO<>();
		Integer pageNo = dto.getPageNo();
		Integer pageSize = dto.getPageSize();
		int offset = (pageNo - 1) * pageSize;
		dto.setOffset(offset);
		Integer total = maintainDeviceDetailMapper.findPageCount(dto);
		pageVO.setTotal(total);
		if (total == 0) {
			pageVO.setData(Collections.emptyList());
			return pageVO;
		}
		List<MaintainDeviceDetailDTO> list = maintainDeviceDetailMapper.findByPage(dto);
		pageVO.setData(list);
		return pageVO;
	}

	@Override
	public List<MaintainDeviceDetailDTO> selectList(MaintainDeviceDetailReqDTO dto) {
		return maintainDeviceDetailMapper.selectList(dto);
	}

	@Override
	public List<MaintainDeviceDetailDTO> listPhoneAndBoundTimeToUpdate(String updateTime) {
		return maintainDeviceDetailMapper.listPhoneAndBoundTimeToUpdate(updateTime);
	}

	@Override
	public List<MaintainDeviceDetailDTO> listServiceTimeToUpdate(String updateTime) {
		return maintainDeviceDetailMapper.listServiceTimeToUpdate(updateTime);
	}

	@Override
	public List<MaintainDeviceDetailDTO> listCancelStatusToUpdate(String updateTime) {
		return maintainDeviceDetailMapper.listCancelStatusToUpdate(updateTime);
	}

	@Override
	public List<MaintainDeviceDetailDTO> listCarIdAndUserId(List<Long> carIds) {
		return maintainDeviceDetailMapper.listCarIdAndUserId(carIds);
	}

	@Override
	public List<MaintainDeviceDetailDTO> listPhoneAndBoundTime(String updateTime) {
		return maintainDeviceDetailMapper.listPhoneAndBoundTime(updateTime);
	}

	@Override
	public List<MaintainDeviceDetailDTO> listServiceTime(String updateTime) {
		return maintainDeviceDetailMapper.listServiceTime(updateTime);
	}

	@Override
	public List<MaintainDeviceDetailDTO> listCancelStatus(String updateTime) {
		return maintainDeviceDetailMapper.listCancelStatus(updateTime);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void handleAndSave(List<MaintainDeviceDetailDTO> dtoList) {
		// 过滤掉carId超过9位的元素
		List<MaintainDeviceDetailDTO> filteredList = filterList(dtoList);
		List<MaintainDeviceDetail> inputList = BeanUtil.copyToList(filteredList, MaintainDeviceDetail.class);
		if(CollUtil.isEmpty(inputList)){
			return;
		}
		List<Long> carIds = new ArrayList<>();
		for (MaintainDeviceDetail maintainDeviceDetail : inputList) {
			carIds.add(maintainDeviceDetail.getCarId());
		}
		// 根据入参carId查询数据库中对应的carId和userId
		List<MaintainDeviceDetailDTO> carIdAndUserIdList = listCarIdAndUserId(carIds);
		List<MaintainDeviceDetail> updateList = new ArrayList<>();
		List<MaintainDeviceDetail> insertList = new ArrayList<>();
		Map<Long,Long> carIdMap = new HashMap<>();
		for (MaintainDeviceDetailDTO maintainDeviceDetailDTO : carIdAndUserIdList) {
			carIdMap.put(maintainDeviceDetailDTO.getCarId(),maintainDeviceDetailDTO.getUserId());
		}
		// 区分增量数据和修改数据
		for (MaintainDeviceDetail inputItem : inputList) {
			// 入参carId和userId
			Long carId = inputItem.getCarId();
			Long userId = inputItem.getUserId();
			// 数据库原本的userId
			Long userIdDb = carIdMap.get(carId);
			if(userIdDb == null){
				// 数据库没有对应id是增量数据
				insertList.add(inputItem);
				// importTime 本地时间转成UTC时间入库
				String importTime = DateTimeUtil.convertLocalTimeToUTC0(
									DateUtil.formatDateTime(inputItem.getImportTime()), 28800);
				inputItem.setImportTime(DateUtil.parse(importTime));
			}
			// carId相同且userId有变化的是修改数据
			if(userIdDb != null && !userIdDb.equals(userId)){
				updateList.add(inputItem);
			}
//				carIds.add(inputItem.getCarId());
		}
		// 插入数据库
		if (insertList.size() > MAX_INSERT_COUNT) {
			List<List<MaintainDeviceDetail>> lists = ListUtils.subList(insertList, MAX_INSERT_COUNT);
			for (List<MaintainDeviceDetail> subList : lists) {
				insertBatch(subList);
			}
		} else {
			insertBatch(insertList);
		}
		// 更新Core库相关字段
		updateBatchCoreByCarId(updateList);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void handleAndUpdate(String time) {
		List<MaintainDeviceDetail> updateList = new ArrayList<>();
		// 手机号、绑定时间更新条件：po待更新数据与origin数据库原数据carId相同，绑定时间不同，待更新手机号不为null
		BiPredicate<MaintainDeviceDetail, MaintainDeviceDetailDTO> boundUpdateCondition =
				(po, origin) -> Objects.equals(po.getCarId(), origin.getCarId())
						&& null != po.getPhone()
						&& ObjectUtil.notEqual(po.getBoundTime(), origin.getBoundTime());
		// 手机号、绑定时间待更新数据 过滤后添加到更新列表
		updateList.addAll(getUpdateData(time, this::listPhoneAndBoundTimeToUpdate,
										this::listPhoneAndBoundTime, boundUpdateCondition));

		// 激活状态、激活时间更新条件：po待更新数据与origin数据库原数据carId相同，激活状态或激活时间不同，待更新激活状态\时间不为null
		BiPredicate<MaintainDeviceDetail, MaintainDeviceDetailDTO> serviceUpdateCondition =
				(po, origin) -> Objects.equals(po.getCarId(), origin.getCarId())
						&& null != po.getServiceStatus() && null != po.getServiceTime()
						&& (ObjectUtil.notEqual(po.getServiceStatus(), origin.getServiceStatus())
						|| ObjectUtil.notEqual(po.getServiceTime(), origin.getServiceTime()));
		// 激活状态、激活时间待更新数据 过滤后添加到更新列表
		updateList.addAll(getUpdateData(time, this::listServiceTimeToUpdate,
										this::listServiceTime, serviceUpdateCondition));

		// 取消订单状态更新条件：po待更新数据与origin数据库原数据carId相同，订单状态不同
		BiPredicate<MaintainDeviceDetail, MaintainDeviceDetailDTO> cancelUpdateCondition =
				(po, origin) -> Objects.equals(po.getCarId(), origin.getCarId())
						&& null != po.getOrderStatus()
						&& ObjectUtil.notEqual(po.getOrderStatus(), origin.getOrderStatus());
		// 取消订单状态待更新数据 过滤后添加到更新列表
		updateList.addAll(getUpdateData(time, this::listCancelStatusToUpdate,
										this::listCancelStatus, cancelUpdateCondition));
		// 更新C端相关字段
		int i = updateBatchClientByCarId(updateList);
		if(i > 0) {
			LogUtil.info("设备详情C端相关字段更新数据：{}", JSON.toJSONString(updateList));
		}
	}

	/**
	 * 过滤待更新数据
	 * @param time
	 * @param toUpdateFunction 待更新列表函数
	 * @param originFunction 数据库原数据函数
	 * @param updateCondition 更新条件
	 * @return
	 */
	private List<MaintainDeviceDetail> getUpdateData(String time,
													 Function<String, List<MaintainDeviceDetailDTO>> toUpdateFunction,
													 Function<String, List<MaintainDeviceDetailDTO>> originFunction,
													 BiPredicate<MaintainDeviceDetail, MaintainDeviceDetailDTO> updateCondition){
		// 查询待更新列表
		List<MaintainDeviceDetailDTO> toUpdateList = toUpdateFunction.apply(time);
		// 过滤carId超过9位的数据
		List<MaintainDeviceDetailDTO> filterList = filterList(toUpdateList);
		if (CollUtil.isNotEmpty(filterList)){
			// 转换成po列表
			List<MaintainDeviceDetail> poList = BeanUtil.copyToList(filterList, MaintainDeviceDetail.class);
			// 查询数据库原本的数据
			List<MaintainDeviceDetailDTO> originList = originFunction.apply(time);
			if (CollUtil.isNotEmpty(originList)){
				// 待更新数据跟原本数据做比较，有变化才加入更新列表
				return poList.stream()
						.filter(po -> null != po
								&& originList.stream()
										.anyMatch(origin -> null != origin
														&& updateCondition.test(po, origin)))
						.collect(Collectors.toList());
			}
		}
		return Collections.emptyList();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatchCoreByCarId(List<MaintainDeviceDetail> maintainDeviceDetailList) {
		if (CollUtil.isNotEmpty(maintainDeviceDetailList)) {
			Date now = DateTimeUtil.getUTCDate();
			for (MaintainDeviceDetail maintainDeviceDetail : maintainDeviceDetailList) {
				maintainDeviceDetail.setUpdateTime(now);
			}
			maintainDeviceDetailMapper.updateBatchCoreByCarId(maintainDeviceDetailList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateBatchClientByCarId(List<MaintainDeviceDetail> maintainDeviceDetailList) {
		if (CollUtil.isNotEmpty(maintainDeviceDetailList)) {
			Date now = DateTimeUtil.getUTCDate();
			for (MaintainDeviceDetail maintainDeviceDetail : maintainDeviceDetailList) {
				maintainDeviceDetail.setUpdateTime(now);
			}
			return maintainDeviceDetailMapper.updateBatchClientByCarId(maintainDeviceDetailList);
		}
		return 0;
	}

	/**
	 * 过滤掉carId超过9位的元素  TODO 待优化
	 * @param list
	 * @return
	 */
	private List<MaintainDeviceDetailDTO> filterList(List<MaintainDeviceDetailDTO> list){
		List<MaintainDeviceDetailDTO> filteredList = new ArrayList<>();
		if (CollUtil.isNotEmpty(list)) {
			for (MaintainDeviceDetailDTO dto : list) {
				if (null != dto && dto.getCarId() <= 999999999L) {
					filteredList.add(dto);
				}
			}
		}
		return filteredList;
	}

	@Override
	public MaintainDeviceDetail selectById(String id) {
		MaintainDeviceDetail maintainDeviceDetail = maintainDeviceDetailMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(maintainDeviceDetail)) {
			return maintainDeviceDetail;
		}
		return null;
	}
	
	@Override
	public MaintainDeviceDetail selectOne(MaintainDeviceDetail maintainDeviceDetail) {
		QueryWrapper<MaintainDeviceDetail> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(maintainDeviceDetail);
		MaintainDeviceDetail maintainDeviceDetailDo = maintainDeviceDetailMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(maintainDeviceDetailDo)) {
			return maintainDeviceDetailDo;
		}
		return null;
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteBatchIds(List<String> ids) {
		return maintainDeviceDetailMapper.deleteBatchIds(ids);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(MaintainDeviceDetail maintainDeviceDetail) {
		Date nowDate = DateUtil.date();
		maintainDeviceDetail.setId(snowflakeId());
		maintainDeviceDetail.setUpdateTime(nowDate);
		maintainDeviceDetail.setCreateTime(nowDate);
		//实体按需转换
		//MaintainDeviceDetail entity = BeanUtil.copyProperties(maintainDeviceDetail,MaintainDeviceDetail.class);
		return maintainDeviceDetailMapper.insert(maintainDeviceDetail);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(MaintainDeviceDetail maintainDeviceDetail) {
		if (ObjectUtil.isEmpty(maintainDeviceDetail)) {
			return -1;
		}
		LambdaUpdateWrapper<MaintainDeviceDetail> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(MaintainDeviceDetail::getId,maintainDeviceDetail.getId());
	    maintainDeviceDetail.setUpdateTime(DateUtil.date());
		return maintainDeviceDetailMapper.update(maintainDeviceDetail, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<MaintainDeviceDetail> maintainDeviceDetailList) {
		if (CollUtil.isNotEmpty(maintainDeviceDetailList)) {
			String utcNowTime = DateTimeUtil.getUTCNowTime();
			DateTime now = DateUtil.parse(utcNowTime);
			for (MaintainDeviceDetail maintainDeviceDetail : maintainDeviceDetailList) {
				maintainDeviceDetail.setId(snowflakeId());
				maintainDeviceDetail.setCreateTime(now);
				maintainDeviceDetail.setUpdateTime(now);
			}
			saveBatch(maintainDeviceDetailList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<MaintainDeviceDetail> maintainDeviceDetailList) {
		if (CollUtil.isNotEmpty(maintainDeviceDetailList)) {
			Date nowDate = DateUtil.date();
			for (MaintainDeviceDetail maintainDeviceDetail : maintainDeviceDetailList) {
				maintainDeviceDetail.setUpdateTime(nowDate);
			}
			updateBatchById(maintainDeviceDetailList);
		}
	}
}
