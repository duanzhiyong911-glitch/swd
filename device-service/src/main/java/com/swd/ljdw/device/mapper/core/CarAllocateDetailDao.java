package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.device.entity.dto.CarImportDetailResDto;
import com.swd.ljdw.device.entity.dto.req.CarAllocateDetailReq;
import com.swd.ljdw.device.entity.dto.res.CarAllocateDetailDto;
import com.swd.ljdw.device.entity.po.CarAllocateDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/26
 */
@Mapper
public interface CarAllocateDetailDao {
    IPage<CarAllocateDetailDto> getList(@Param("page") IPage<CarImportDetailResDto> page, @Param("param") CarAllocateDetailReq req);

    void insertBatch(List<CarAllocateDetail> sub);
}
