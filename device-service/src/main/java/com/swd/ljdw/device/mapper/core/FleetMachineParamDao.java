package com.swd.ljdw.device.mapper.core;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2024/7/8
 */
@Mapper
public interface FleetMachineParamDao {

    String selectParamNameByMachineType(@Param("machineType") Integer machineType, @Param("businessType") Integer businessType, @Param("functionType") Integer functionType);

    List<Integer> selectMachineTypeByFunctionType(@Param("functionType") Integer functionType);
}
