package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.po.statistical.DeviceMonthlyStatisticalArchive;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Mayn
 */
@Mapper
public interface DeviceMonthlyStatisticalArchiveMapper extends BaseMapper<DeviceMonthlyStatisticalArchive> {

	void batchInsert (@Param("archives") List<DeviceMonthlyStatisticalArchive> archives);
}
