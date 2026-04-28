package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.api.pojo.user.driverpunch.DriverPunchDTO;
import com.swd.ljdw.user.entity.pojo.DriverPunch;
import com.swd.ljdw.user.entity.pojo.DriverPunchStaDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.cursor.Cursor;

import java.util.List;

/**
 * @Description 司机打卡DAO
 * @Author ZCone
 * @Since 2023/6/21 16:02
 */
@Mapper
public interface DriverPunchDao extends BaseMapper<DriverPunch> {
    void punch(DriverPunch driverPunch);

    Integer findByCarIdAndPunchTime(@Param("carId") Long carId, @Param("punchTime") String punchTime);

    Long getLastDriverPunchId(@Param("carId") Long carId, @Param("time") String time);

    void withdrawal(DriverPunch driverPunch);
    
    @Options(fetchSize = Integer.MIN_VALUE)
    Cursor<DriverPunch> getDetailExportCursor(DriverPunchDTO driverPunchDTO);

    Integer countDetailExportCursor(DriverPunchDTO driverPunchDTO);
    
    List<DriverPunch> getDetailExportList(DriverPunchDTO driverPunchDTO);
    
    Integer getDetailExportCount(DriverPunchDTO driverPunchDTO);
    
    Integer getPunchStaCount(DriverPunchStaDTO reqDto);
    
    List<DriverPunch> getPunchStaList(DriverPunchStaDTO reqDto);
}
