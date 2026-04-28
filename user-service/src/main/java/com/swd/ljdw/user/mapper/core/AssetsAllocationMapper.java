package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.po.AssetsAllocation;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsAllocationCountVo;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsAllocationDto;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsAllocationVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description 金域医学-调拨记录
 * @Author ZCone
 * @Since 2022/8/8 10:03
 */
public interface AssetsAllocationMapper {

    /**
     * 查询调拨记录
     */
    List<AssetsAllocationVo> queryAllocation(AssetsAllocationDto dto);

    /**
     * 统计调入次数
     */
    List<AssetsAllocationCountVo> countAllocation(@Param("startDate") String startDate, @Param("endDate") String endDate);

    void insert(AssetsAllocation assetsAllocation);
}
