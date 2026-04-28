package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.mapper.core.OrderRelateMapper;
import com.swd.ljdw.function.pack.entity.pojo.Package.OrderRelate;
import com.swd.ljdw.function.pack.service.IOrderRelateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * OrderRelateServiceImpl :  服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：OrderRelateDTO orderRelateDTO
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderRelateServiceImpl extends ServiceImpl<OrderRelateMapper,OrderRelate> implements IOrderRelateService {
	/**
	 * mapper接口
	 */
	private final OrderRelateMapper orderRelateMapper;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}


	@Override
	public PageVO<OrderRelate> selectPage(int pageNo, int pageSize, OrderRelate orderRelate) {
		PageVO<OrderRelate> pageVO = new PageVO<>();
		int offset = (pageNo - 1) * pageSize;
//		LambdaQueryWrapper<OrderRelate> queryWrapper = buildCondition(orderRelate);
//		List<OrderRelate> list = orderRelateMapper.selectList(queryWrapper);
//		Long total = orderRelateMapper.selectCount(queryWrapper);
//		pageVO.setData(list);
//		pageVO.setTotal(total);
		return pageVO;
	}
	
	@Override
	public OrderRelate selectById(String id) {
		OrderRelate orderRelate = orderRelateMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(orderRelate)) {
			return orderRelate;
		}
		return null;
	}
	
	@Override
	public OrderRelate selectOne(OrderRelate orderRelate) {
		QueryWrapper<OrderRelate> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(orderRelate);
		OrderRelate orderRelateDo = orderRelateMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(orderRelateDo)) {
			return orderRelateDo;
		}
		return null;
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteBatchIds(List<String> ids) {
		return orderRelateMapper.deleteBatchIds(ids);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(OrderRelate orderRelate) {
		Date nowDate = DateTimeUtil.getUTCDate();
		orderRelate.setId(snowflakeId());
		orderRelate.setUpdateTime(nowDate);
		orderRelate.setCreateTime(nowDate);
		//实体按需转换
		//OrderRelate entity = BeanUtil.copyProperties(orderRelate,OrderRelate.class);
		return orderRelateMapper.insert(orderRelate);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(OrderRelate orderRelate) {
		if (ObjectUtil.isEmpty(orderRelate)) {
			return -1;
		}
		LambdaUpdateWrapper<OrderRelate> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(OrderRelate::getId,orderRelate.getId());
	    orderRelate.setUpdateTime(DateTimeUtil.getUTCDate());
		return orderRelateMapper.update(orderRelate, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<OrderRelate> orderRelateList) {
		if (CollUtil.isNotEmpty(orderRelateList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (OrderRelate orderRelate : orderRelateList) {
				orderRelate.setId(snowflakeId());
				orderRelate.setCreateTime(nowDate);
				orderRelate.setUpdateTime(nowDate);
			}
			saveBatch(orderRelateList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<OrderRelate> orderRelateList) {
		if (CollUtil.isNotEmpty(orderRelateList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (OrderRelate orderRelate : orderRelateList) {
				orderRelate.setUpdateTime(nowDate);
			}
			updateBatchById(orderRelateList);
		}
	}

	@Override
	public Long selectNoShipOrder(Long orderId) {
		return orderRelateMapper.selectNoShipOrder(orderId);
	}
}
