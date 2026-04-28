package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.po.statistical.DeviceSalesStatistical;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DeviceSalesStatisticalMapper extends BaseMapper<DeviceSalesStatistical> {

	void batchInsert (@Param("sales") List<DeviceSalesStatistical> sales);
}
