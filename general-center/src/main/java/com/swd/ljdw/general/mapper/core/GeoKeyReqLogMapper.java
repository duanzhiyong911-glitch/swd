package com.swd.ljdw.general.mapper.core;

import com.swd.ljdw.general.entity.po.GeoKeyReqLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface GeoKeyReqLogMapper {
	Integer insert(GeoKeyReqLog reqLog);

    int clearInvalidLimit(@Param("invalidDateTime") String invalidDateTime, @Param("clearInvalidLimit") int clearInvalidLimit);
}
