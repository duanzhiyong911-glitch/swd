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
import com.swd.ljdw.function.pack.entity.pojo.activity.PopUpWindow;
import com.swd.ljdw.function.pack.mapper.core.PopUpWindowMapper;
import com.swd.ljdw.function.pack.service.common.IPopUpWindowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * PopUpWindowServiceImpl :  服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：PopUpWindowDTO popUpWindowDTO
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PopUpWindowServiceImpl extends ServiceImpl<PopUpWindowMapper, PopUpWindow> implements IPopUpWindowService {
	/**
	 * mapper接口
	 */
	private final PopUpWindowMapper popUpWindowMapper;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}


	
	@Override
	public PopUpWindow selectById(String id) {
		PopUpWindow popUpWindow = popUpWindowMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(popUpWindow)) {
			return popUpWindow;
		}
		return null;
	}
	
	@Override
	public PopUpWindow selectOne(PopUpWindow popUpWindow) {
		QueryWrapper<PopUpWindow> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(popUpWindow);
		PopUpWindow popUpWindowDo = popUpWindowMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(popUpWindowDo)) {
			return popUpWindowDo;
		}
		return null;
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteBatchIds(List<String> ids) {
		return popUpWindowMapper.deleteBatchIds(ids);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(PopUpWindow popUpWindow) {
		Date nowDate = DateTimeUtil.getUTCDate();
		popUpWindow.setId(snowflakeId());
		popUpWindow.setUpdateTime(nowDate);
		popUpWindow.setCreateTime(nowDate);
		//实体按需转换
		//PopUpWindow entity = BeanUtil.copyProperties(popUpWindow,PopUpWindow.class);
		return popUpWindowMapper.insert(popUpWindow);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(PopUpWindow popUpWindow) {
		if (ObjectUtil.isEmpty(popUpWindow)) {
			return -1;
		}
		LambdaUpdateWrapper<PopUpWindow> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(PopUpWindow::getId,popUpWindow.getId());
	    popUpWindow.setUpdateTime(DateTimeUtil.getUTCDate());
		return popUpWindowMapper.update(popUpWindow, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<PopUpWindow> popUpWindowList) {
		if (CollUtil.isNotEmpty(popUpWindowList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (PopUpWindow popUpWindow : popUpWindowList) {
				popUpWindow.setId(snowflakeId());
				popUpWindow.setCreateTime(nowDate);
				popUpWindow.setUpdateTime(nowDate);
			}
			saveBatch(popUpWindowList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<PopUpWindow> popUpWindowList) {
		if (CollUtil.isNotEmpty(popUpWindowList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (PopUpWindow popUpWindow : popUpWindowList) {
				popUpWindow.setUpdateTime(nowDate);
			}
			updateBatchById(popUpWindowList);
		}
	}

	@Override
	public PopUpWindow selectWindow(Integer warmUpFreeWindow, Long activityId) {
		LambdaQueryWrapper<PopUpWindow> eq = Wrappers.lambdaQuery(PopUpWindow.class)
				.eq(PopUpWindow::getActivityId, activityId)
				.eq(PopUpWindow::getWindowType, warmUpFreeWindow);
		return popUpWindowMapper.selectOne(eq);
	}
}
