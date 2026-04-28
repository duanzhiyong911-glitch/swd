package com.swd.ljdw.function.pack.service.common.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.mapper.core.ButtonMapper;
import com.swd.ljdw.function.pack.entity.pojo.activity.Button;
import com.swd.ljdw.function.pack.service.common.IButtonService;
import com.swd.ljdw.commons.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * ButtonServiceImpl :  服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：ButtonDTO buttonDTO
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ButtonServiceImpl extends ServiceImpl<ButtonMapper, Button> implements IButtonService {
	/**
	 * mapper接口
	 */
	private final ButtonMapper buttonMapper;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}

	
	@Override
	public Button selectById(String id) {
		Button button = buttonMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(button)) {
			return button;
		}
		return null;
	}
	
	@Override
	public Button selectOne(Button button) {
		QueryWrapper<Button> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(button);
		Button buttonDo = buttonMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(buttonDo)) {
			return buttonDo;
		}
		return null;
	}

	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(Button button) {
		Date nowDate = DateTimeUtil.getUTCDate();
		button.setId(snowflakeId());
		button.setUpdateTime(nowDate);
		button.setCreateTime(nowDate);
		//实体按需转换
		//Button entity = BeanUtil.copyProperties(button,Button.class);
		return buttonMapper.insert(button);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(Button button) {
		if (ObjectUtil.isEmpty(button)) {
			return -1;
		}
		LambdaUpdateWrapper<Button> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(Button::getId,button.getId());
	    button.setUpdateTime(DateTimeUtil.getUTCDate());
		return buttonMapper.update(button, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<Button> buttonList) {
		if (CollUtil.isNotEmpty(buttonList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (Button button : buttonList) {
				button.setId(snowflakeId());
				button.setCreateTime(nowDate);
				button.setUpdateTime(nowDate);
			}
			saveBatch(buttonList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<Button> buttonList) {
		if (CollUtil.isNotEmpty(buttonList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (Button button : buttonList) {
				button.setUpdateTime(nowDate);
			}
			updateBatchById(buttonList);
		}
	}
}
