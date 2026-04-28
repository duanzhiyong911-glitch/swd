package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.po.Pet;
import org.apache.ibatis.annotations.Mapper;

/**
 *  Mapper 接口
 *
 * @author : icxx
 * @since 2023-08-23
 * @version 1.0
 */
@Mapper
public interface PetMapper extends BaseMapper<Pet> {
}
