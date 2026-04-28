package com.swd.ljdw.multimedia.mapper.core;

import com.swd.ljdw.multimedia.entity.FunctionChannelEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.api.pojo.multimedia.MachineChannelDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 设备功能通道表 Mapper 接口
 * </p>
 *
 * @author ch
 * @since 2025-11-24
 */
@Mapper
public interface FunctionChannelMapper extends BaseMapper<FunctionChannelEntity> {

    List<MachineChannelDto> getChannelInfoByFunctionId(@Param("functionIds") List<Integer> functionIds);
}
