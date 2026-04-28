package com.swd.ljdw.device.service.statistical;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.device.entity.po.statistical.DeviceSalesStatistical;
import com.swd.ljdw.device.mapper.core.DeviceSalesStatisticalMapper;
import org.springframework.stereotype.Service;

/**
 * @description:
 * @author: yanliang
 * @create: 2025-06-13 12:26
 **/
@Service
public class DeviceSalesDeviceStatisticalServiceImpl
		extends ServiceImpl<DeviceSalesStatisticalMapper, DeviceSalesStatistical>
		implements DeviceSalesDeviceStatisticalService {}
