package com.swd.ljdw.device.mapper.core;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.pojo.carTask.TCarWorkTimerStatus;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TCarWorkTimerStatusDao {

    void insert(TCarWorkTimerStatus carWorkTimerStatus);

    void update(TCarWorkTimerStatus carWorkTimerStatus);
}
