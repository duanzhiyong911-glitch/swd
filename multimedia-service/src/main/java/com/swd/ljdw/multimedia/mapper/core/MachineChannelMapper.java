package com.swd.ljdw.multimedia.mapper.core;


import com.swd.ljdw.multimedia.entity.dto.req.MachineChannelReqDto;
import com.swd.ljdw.multimedia.entity.po.MachineChannelPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 车辆dao
 *
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
@Mapper
@Component
public interface MachineChannelMapper {

    List<MachineChannelPo> getMachineChannelInfo(@Param("reqDto") MachineChannelReqDto machineChannelReqDto);

    List<MachineChannelPo> getMachineChannelByTypes(@Param("machineTypes") List<Integer> machineTypes);
}