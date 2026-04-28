package com.swd.ljdw.device.service.fleet;

import java.util.List;

/**
 * @author LSY
 * @since 2024/7/8
 */
public interface FleetMachineParamService {

    String selectParamNameByMachineType(Integer machineType, Integer businessType, Integer functionType);

    List<Integer> selectMachineTypeByFunctionType(Integer functionType);
}
