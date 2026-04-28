package com.swd.ljdw.general.feign;

import com.swd.ljdw.general.entity.pojo.MachineType;

import java.util.List;

/**
 * @author zcone
 */
public interface MachineTypeService {

    List<MachineType> getAll();

    List<MachineType> getAllByBuzType(Integer buzType);

}
