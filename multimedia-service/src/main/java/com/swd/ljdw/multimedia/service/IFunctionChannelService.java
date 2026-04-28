package com.swd.ljdw.multimedia.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.multimedia.entity.FunctionChannelEntity;
import com.swd.ljdw.api.pojo.multimedia.MachineChannelDto;

import java.util.List;

/**
 * <p>
 * 设备功能通道表 服务类
 * </p>
 *
 * @author ch
 * @since 2025-11-24
 */
public interface IFunctionChannelService extends IService<FunctionChannelEntity> {


    List<MachineChannelDto> getChannelInfoByFunctionId(List<Integer> functionIds);

}
