package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.dto.mid.MachineTypeDto;
import com.swd.ljdw.user.entity.pojo.MachineType;

import java.util.List;

/**
 * @author zcone
 */
public interface MachineTypeService {

    List<MachineType> getAll();

    /**
     * 根据设备类型id查询
     * @param machineTypeId
     * @return
     */
    MachineTypeDto getByMachineTypeId(Integer machineTypeId);

}
