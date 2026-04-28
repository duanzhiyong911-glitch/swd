package com.swd.ljdw.function.pack.service.common.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.mapper.core.LabelMapper;
import com.swd.ljdw.function.pack.entity.pojo.activity.Label;
import com.swd.ljdw.function.pack.service.common.ILabelService;
import com.swd.ljdw.commons.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * LabelServiceImpl :  服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：LabelDTO labelDTO
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LabelServiceImpl extends ServiceImpl<LabelMapper, Label> implements ILabelService {
	/**
	 * mapper接口
	 */
	private final LabelMapper labelMapper;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}

	@Override
	public Label selectById(String id) {
		Label label = labelMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(label)) {
			return label;
		}
		return null;
	}
	
	@Override
	public Label selectOne(Label label) {
		QueryWrapper<Label> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(label);
		Label labelDo = labelMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(labelDo)) {
			return labelDo;
		}
		return null;
	}
	

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(Label label) {
		Date nowDate = DateTimeUtil.getUTCDate();
		label.setId(snowflakeId());
		label.setUpdateTime(nowDate);
		label.setCreateTime(nowDate);
		//实体按需转换
		//Label entity = BeanUtil.copyProperties(label,Label.class);
		return labelMapper.insert(label);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(Label label) {
		if (ObjectUtil.isEmpty(label)) {
			return -1;
		}
		LambdaUpdateWrapper<Label> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(Label::getId,label.getId());
	    label.setUpdateTime(DateTimeUtil.getUTCDate());
		return labelMapper.update(label, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<Label> labelList) {
		if (CollUtil.isNotEmpty(labelList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (Label label : labelList) {
				label.setId(snowflakeId());
				label.setCreateTime(nowDate);
				label.setUpdateTime(nowDate);
			}
			saveBatch(labelList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<Label> labelList) {
		if (CollUtil.isNotEmpty(labelList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (Label label : labelList) {
				label.setUpdateTime(nowDate);
			}
			updateBatchById(labelList);
		}
	}
}
