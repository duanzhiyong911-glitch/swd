package com.swd.ljdw.function.pack.service.common.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.mapper.core.BuriedSceneMapper;
import com.swd.ljdw.function.pack.entity.pojo.activity.BuriedScene;
import com.swd.ljdw.function.pack.service.common.IBuriedSceneService;
import com.swd.ljdw.commons.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * BuriedSceneServiceImpl :  服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：BuriedSceneDTO buriedSceneDTO
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BuriedSceneServiceImpl extends ServiceImpl<BuriedSceneMapper, BuriedScene> implements IBuriedSceneService {
	/**
	 * mapper接口
	 */
	private final BuriedSceneMapper buriedSceneMapper;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}

	
	@Override
	public BuriedScene selectById(String id) {
		BuriedScene buriedScene = buriedSceneMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(buriedScene)) {
			return buriedScene;
		}
		return null;
	}
	
	@Override
	public BuriedScene selectOne(BuriedScene buriedScene) {
		QueryWrapper<BuriedScene> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(buriedScene);
		BuriedScene buriedSceneDo = buriedSceneMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(buriedSceneDo)) {
			return buriedSceneDo;
		}
		return null;
	}
	

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(BuriedScene buriedScene) {
		Date nowDate = DateTimeUtil.getUTCDate();
		buriedScene.setId(snowflakeId());
		buriedScene.setUpdateTime(nowDate);
		buriedScene.setCreateTime(nowDate);
		//实体按需转换
		//BuriedScene entity = BeanUtil.copyProperties(buriedScene,BuriedScene.class);
		return buriedSceneMapper.insert(buriedScene);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(BuriedScene buriedScene) {
		if (ObjectUtil.isEmpty(buriedScene)) {
			return -1;
		}
		LambdaUpdateWrapper<BuriedScene> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(BuriedScene::getId,buriedScene.getId());
	    buriedScene.setUpdateTime(DateTimeUtil.getUTCDate());
		return buriedSceneMapper.update(buriedScene, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<BuriedScene> buriedSceneList) {
		if (CollUtil.isNotEmpty(buriedSceneList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (BuriedScene buriedScene : buriedSceneList) {
				buriedScene.setId(snowflakeId());
				buriedScene.setCreateTime(nowDate);
				buriedScene.setUpdateTime(nowDate);
			}
			saveBatch(buriedSceneList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<BuriedScene> buriedSceneList) {
		if (CollUtil.isNotEmpty(buriedSceneList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (BuriedScene buriedScene : buriedSceneList) {
				buriedScene.setUpdateTime(nowDate);
			}
			updateBatchById(buriedSceneList);
		}
	}

	@Override
	public BuriedScene selectScene(Long activityId, Integer layoutType, Integer windowType) {
		LambdaQueryWrapper<BuriedScene> eq = Wrappers.lambdaQuery(BuriedScene.class)
				.eq(BuriedScene::getActivityId, activityId)
				.eq(BuriedScene::getLayoutType, layoutType)
				.eq(BuriedScene::getLayoutId, windowType);
		return buriedSceneMapper.selectOne(eq);
	}
}
