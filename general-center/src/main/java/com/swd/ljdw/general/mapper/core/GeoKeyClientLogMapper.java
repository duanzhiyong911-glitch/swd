package com.swd.ljdw.general.mapper.core;

import com.swd.ljdw.general.entity.po.GeoKeyClientLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GeoKeyClientLogMapper {
	
	Integer insertBatch(@Param("list") List<GeoKeyClientLog> list);

	int clearInvalidLimit(@Param("invalidDateTime") String invalidDateTime, @Param("clearInvalidLimit") int clearInvalidLimit);
}
