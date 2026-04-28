package com.swd.ljdw.device.service.fleet.impl;

import com.swd.ljdw.device.mapper.core.FleetMachineParamDao;
import com.swd.ljdw.device.service.fleet.FleetMachineParamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author LSY
 * @since 2024/7/8
 */
@Service
public class FleetMachineParamServiceImpl implements FleetMachineParamService {
    @Autowired
    private FleetMachineParamDao fleetMachineParamDao;

    @Override
    public String selectParamNameByMachineType(Integer machineType, Integer businessType, Integer functionType) {
        return fleetMachineParamDao.selectParamNameByMachineType(machineType, businessType, functionType);
    }

    @Override
    public List<Integer> selectMachineTypeByFunctionType(Integer functionType) {
        return fleetMachineParamDao.selectMachineTypeByFunctionType(functionType);
    }
}
