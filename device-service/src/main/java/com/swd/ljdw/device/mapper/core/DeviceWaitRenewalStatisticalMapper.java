package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.dto.SummaryUserWaitRenewalDto;
import com.swd.ljdw.device.entity.po.statistical.DeviceWaitRenewalStatistical;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Mayn
 */
@Mapper
public interface DeviceWaitRenewalStatisticalMapper extends BaseMapper<DeviceWaitRenewalStatistical> {

	/**
	 * 批量写入待续费设备统计
	 */
	void batchInsert (@Param("statisticalList") List<DeviceWaitRenewalStatistical> statisticalList);

	/**
	 * 获取用户 待续费设备量
	 */
	List<SummaryUserWaitRenewalDto> getUserWaitRenewal (@Param("entIds") List<Long> entIds, @Param("beginOfMonth") String beginOfMonth);

}
