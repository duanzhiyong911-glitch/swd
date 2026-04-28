package com.swd.ljdw.location.mapper.loc;



import com.swd.ljdw.location.entity.po.GenPosition;
import org.apache.ibatis.annotations.Param;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface GenPositionDao {

	void insertBatch(Map<String,Object> params);


	ArrayList<GenPosition> getByImeiAndTime(Map<String, Object> params);
	List<GenPosition> getByTime(@Param("time") String time);

	String getMaxImei();
	
	List<GenPosition> getByBaseList(@Param("imei") String imei);
}