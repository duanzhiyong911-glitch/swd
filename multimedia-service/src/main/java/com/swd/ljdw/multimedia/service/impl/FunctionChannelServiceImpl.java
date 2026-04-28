package com.swd.ljdw.multimedia.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.multimedia.MachineChannelDto;
import com.swd.ljdw.multimedia.entity.FunctionChannelEntity;
import com.swd.ljdw.multimedia.mapper.core.FunctionChannelMapper;
import com.swd.ljdw.multimedia.service.IFunctionChannelService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 设备功能通道表 服务实现类
 * </p>
 *
 * @author ch
 * @since 2025-11-24
 */
@Service
public class FunctionChannelServiceImpl extends ServiceImpl<FunctionChannelMapper, FunctionChannelEntity> implements IFunctionChannelService {

    @Override
    public List<MachineChannelDto> getChannelInfoByFunctionId(List<Integer> functionIds) {
        if (CollectionUtils.isEmpty(functionIds)) {
            return Collections.emptyList();
        }
        return baseMapper.getChannelInfoByFunctionId(functionIds);
    }
}
