package com.swd.ljdw.function.pack.service.common.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.entity.pojo.activity.Activity;
import com.swd.ljdw.function.pack.mapper.core.ActivityMapper;
import com.swd.ljdw.function.pack.service.common.IActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * ActivityServiceImpl :  服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：ActivityDTO activityDTO
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements IActivityService {
	/**
	 * mapper接口
	 */
	private final ActivityMapper activityMapper;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}

	@Override
	public Activity selectById(String id) {
		Activity activity = activityMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(activity)) {
			return activity;
		}
		return null;
	}
	
	@Override
	public Activity selectOne(Activity activity) {
		QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(activity);
		Activity activityDo = activityMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(activityDo)) {
			return activityDo;
		}
		return null;
	}

	@Override
//	@Transactional(rollbackFor = Exception.class)
	public int insert(Activity activity) {
		Date nowDate = DateTimeUtil.getUTCDate();
		activity.setId(snowflakeId());
		activity.setUpdateTime(nowDate);
		activity.setCreateTime(nowDate);
		//实体按需转换
		//Activity entity = BeanUtil.copyProperties(activity,Activity.class);
		return activityMapper.insert(activity);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(Activity activity) {
		if (ObjectUtil.isEmpty(activity)) {
			return -1;
		}
		LambdaUpdateWrapper<Activity> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(Activity::getId,activity.getId());
	    activity.setUpdateTime(DateTimeUtil.getUTCDate());
		return activityMapper.update(activity, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<Activity> activityList) {
		if (CollUtil.isNotEmpty(activityList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (Activity activity : activityList) {
				activity.setId(snowflakeId());
				activity.setCreateTime(nowDate);
				activity.setUpdateTime(nowDate);
			}
			saveBatch(activityList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<Activity> activityList) {
		if (CollUtil.isNotEmpty(activityList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (Activity activity : activityList) {
				activity.setUpdateTime(nowDate);
			}
			updateBatchById(activityList);
		}
	}

	@Override
	public Activity selectActivity(Long activityId) {
		LambdaQueryWrapper<Activity> eq = Wrappers.lambdaQuery(Activity.class)
				.eq(Activity::getId, activityId)
				.eq(Activity::getStatus, YseOrNoConstant.YES);
		return activityMapper.selectOne(eq);
	}

	@Override
	public Activity selectActiviting() {
		Date now = DateTimeUtil.getUTCDate();
		LambdaQueryWrapper<Activity> eq = Wrappers.lambdaQuery(Activity.class)
				.le(Activity::getStartTime,now)
				.ge(Activity::getEndTime,now)
				.eq(Activity::getStatus, YseOrNoConstant.YES);
		return activityMapper.selectOne(eq);
	}
}
