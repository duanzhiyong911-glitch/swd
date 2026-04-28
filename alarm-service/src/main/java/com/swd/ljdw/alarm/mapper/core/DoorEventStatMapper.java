package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.alarm.entity.DoorEventStat;
import com.swd.ljdw.alarm.entity.dto.req.DoorEventStatReq;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author lrk
 * @date 2025/11/24
 */
public interface DoorEventStatMapper extends BaseMapper<DoorEventStat> {

    DoorEventStat selectLastRecord(@Param("carId") Long carId, @Param("doorContactNumber") Integer doorContactNumber);

    void updateLastOpenRecord(@Param("id") Long id, @Param("diffSeconds") long diffSeconds, @Param("closeTime") String closeTime);

    long count(@Param("statReq") DoorEventStatReq doorEventStatReq);

    List<DoorEventStat> pageList(@Param("statReq") DoorEventStatReq doorEventStatReq);

}
