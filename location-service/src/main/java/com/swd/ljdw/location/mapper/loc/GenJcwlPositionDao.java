package com.swd.ljdw.location.mapper.loc;


import com.swd.ljdw.location.entity.po.GenPosition;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface GenJcwlPositionDao {

    void insertJcwlBatch(Map<String, Object> params);

    List<GenPosition> getByStartTimeAndEndTime(@Param("startTime") String startTime, @Param("endTime") String endTime);

}