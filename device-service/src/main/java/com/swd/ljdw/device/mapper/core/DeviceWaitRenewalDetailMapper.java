package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.po.statistical.DeviceWaitRenewalDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DeviceWaitRenewalDetailMapper extends BaseMapper<DeviceWaitRenewalDetail> {


	void insertBatch (@Param("waitRenewalDetailList") List<DeviceWaitRenewalDetail> waitRenewalDetailList);
}
