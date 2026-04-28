package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.function.CarFunction;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientCarFunctionDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/12 11:35
 */
@Mapper
public interface CarFunctionMapper extends BaseMapper<CarFunction> {

    void batchInsert(@Param("carFunctionList") List<CarFunction> carFunctionList);

    void updateByCarId(CarFunction carFunction);

    List<CarFunction> getCarFunctionsByCarIds(List<Long> carIds);

    /**
     * 连表查询(client_car_function->client_function_server_time)
     * @param deviceId 设备Id
     * @param funcId 功能Id
     * @return ClientCarFunctionDto
     */
    ClientCarFunctionDto selectUnionServerTime(@Param("deviceId") Long deviceId, @Param("funcId") Long funcId);

}
