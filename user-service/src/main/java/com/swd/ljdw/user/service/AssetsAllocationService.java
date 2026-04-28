package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.kingmed.AssetsAllocationDto;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsAllocationResultVo;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsAllocationVo;

import java.util.List;

/**
 * @Description 金域医学-调拨记录
 * @Author ZCone
 * @Since 2022/8/5 14:49
 */
public interface AssetsAllocationService {

    /**
     * 获取调拨记录
     */
    List<AssetsAllocationVo> queryAllocation(AssetsAllocationDto dto);

    /**
     * 统计每月调拨次数
     */
    AssetsAllocationResultVo countAllocation(AssetsAllocationDto dto);
}
