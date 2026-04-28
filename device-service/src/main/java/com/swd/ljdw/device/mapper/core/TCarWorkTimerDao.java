package com.swd.ljdw.device.mapper.core;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.pojo.carTask.TCarWorkTimer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Mapper
public interface TCarWorkTimerDao {
    TCarWorkTimer getByImei(@Param("imei")String imei);

    int insert(TCarWorkTimer carWorkTimerTemp);

    int update(TCarWorkTimer carWorkTimerTemp);

    /**
     * 查找在当前时间点，有定时任务的设备
     * @return
     */
    List<TCarWorkTimer> selectEnableWork(@Param("flag") Boolean flag,@Param("today") LocalDate today,@Param("nowTime") LocalTime nowTime);
}
