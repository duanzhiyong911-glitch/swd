package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.device.entity.dto.req.CarAllocateReq;
import com.swd.ljdw.device.entity.po.CarAllocate;
import com.swd.ljdw.device.entity.po.CarImport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/26
 */
@Mapper
public interface CarAllocateDao {
    CarAllocate get(Long allocateId);

    void insert(CarAllocate carAllocate);

    IPage<CarAllocate> getPage(@Param("page") Page<CarImport> page, @Param("deptIdList") List<Long> deptIdList, @Param("startTime") String startTime, @Param("endTime") String endTime);
}
