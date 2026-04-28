package com.swd.ljdw.device.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.device.entity.po.Pet;
import com.swd.ljdw.device.mapper.core.PetMapper;
import com.swd.ljdw.device.service.IPetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * PetServiceImpl :  服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：PetDTO petDTO
 *
 * @author : icxx
 * @since 2023-08-23
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PetServiceImpl extends ServiceImpl<PetMapper, Pet> implements IPetService {
	/**
	 * mapper接口
	 */
	private final PetMapper petMapper;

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
	* @param pet 传输实例类
	* @return the lambda query wrapper
	*/
	private LambdaQueryWrapper<Pet> buildCondition(Pet pet) {
		LambdaQueryWrapper<Pet> wrapper = new LambdaQueryWrapper<>();

		//字符串用like
//		if (CharSequenceUtil.isNotBlank(pet.getImei())) {
//			wrapper.like(Pet::getImei,pet.getImei());
//		}

		//默认按创建时间降序
		wrapper.orderByDesc(Pet::getCreateTime);
		return wrapper;
	}
	
	@Override
	public Pet selectById(String id) {
		Pet pet = petMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(pet)) {
			return pet;
		}
		return null;
	}
	
	@Override
	public Pet selectOne(Pet pet) {
		QueryWrapper<Pet> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(pet);
		Pet petDo = petMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(petDo)) {
			return petDo;
		}
		return null;
	}

	@Override
	public Pet selectByImei(String imei) {
		LambdaQueryWrapper<Pet> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(Pet::getImei,imei);
		Pet petDo = petMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(petDo)) {
			return petDo;
		}
		return null;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(Pet pet) {
		Date nowDate = DateUtil.date();
		pet.setId(snowflakeId());
		pet.setUpdateTime(nowDate);
		pet.setCreateTime(nowDate);
		//实体按需转换
		//Pet entity = BeanUtil.copyProperties(pet,Pet.class);
		return petMapper.insert(pet);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(Pet pet) {
		if (ObjectUtil.isEmpty(pet)) {
			return -1;
		}
		LambdaUpdateWrapper<Pet> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(Pet::getId,pet.getId());
	    pet.setUpdateTime(DateUtil.date());
		return petMapper.update(pet, updateWrapper);
	}

}
