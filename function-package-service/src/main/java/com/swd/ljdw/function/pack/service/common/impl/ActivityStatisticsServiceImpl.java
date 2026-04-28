package com.swd.ljdw.function.pack.service.common.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.entity.pojo.activity.ActivityStatistics;
import com.swd.ljdw.function.pack.mapper.core.ActivityStatisticsMapper;
import com.swd.ljdw.function.pack.service.common.IActivityStatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * ActivityStatisticsServiceImpl :  服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：ActivityStatisticsDTO activityStatisticsDTO
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityStatisticsServiceImpl extends ServiceImpl<ActivityStatisticsMapper, ActivityStatistics> implements IActivityStatisticsService {
	/**
	 * mapper接口
	 */
	private final ActivityStatisticsMapper activityStatisticsMapper;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}


	
	@Override
	public ActivityStatistics selectById(String id) {
		ActivityStatistics activityStatistics = activityStatisticsMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(activityStatistics)) {
			return activityStatistics;
		}
		return null;
	}
	
	@Override
	public ActivityStatistics selectOne(ActivityStatistics activityStatistics) {
		QueryWrapper<ActivityStatistics> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(activityStatistics);
		ActivityStatistics activityStatisticsDo = activityStatisticsMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(activityStatisticsDo)) {
			return activityStatisticsDo;
		}
		return null;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(ActivityStatistics activityStatistics) {
		Date nowDate = DateTimeUtil.getUTCDate();
		activityStatistics.setId(snowflakeId());
		activityStatistics.setUpdateTime(nowDate);
		activityStatistics.setCreateTime(nowDate);
		//实体按需转换
		//ActivityStatistics entity = BeanUtil.copyProperties(activityStatistics,ActivityStatistics.class);
		return activityStatisticsMapper.insert(activityStatistics);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(ActivityStatistics activityStatistics) {
		if (ObjectUtil.isEmpty(activityStatistics)) {
			return -1;
		}
		LambdaUpdateWrapper<ActivityStatistics> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(ActivityStatistics::getId,activityStatistics.getId());
	    activityStatistics.setUpdateTime(DateTimeUtil.getUTCDate());
		return activityStatisticsMapper.update(activityStatistics, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<ActivityStatistics> activityStatisticsList) {
		if (CollUtil.isNotEmpty(activityStatisticsList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (ActivityStatistics activityStatistics : activityStatisticsList) {
				activityStatistics.setId(snowflakeId());
				activityStatistics.setCreateTime(nowDate);
				activityStatistics.setUpdateTime(nowDate);
			}
			saveBatch(activityStatisticsList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<ActivityStatistics> activityStatisticsList) {
		if (CollUtil.isNotEmpty(activityStatisticsList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (ActivityStatistics activityStatistics : activityStatisticsList) {
				activityStatistics.setUpdateTime(nowDate);
			}
			updateBatchById(activityStatisticsList);
		}
	}
}
