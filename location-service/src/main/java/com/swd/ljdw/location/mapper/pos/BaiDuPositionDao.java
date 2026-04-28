package com.swd.ljdw.location.mapper.pos;

import com.swd.ljdw.location.entity.po.BaiDuPosition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BaiDuPositionDao {

    int insert(@Param("baiDuPosition") BaiDuPosition baiDuPosition);

    BaiDuPosition select(@Param("imeiStartEndTime") String imeiStartEndTime);
}
