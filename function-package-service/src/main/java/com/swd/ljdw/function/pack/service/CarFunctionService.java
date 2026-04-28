package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.dto.mq.CarLifeCycleEventDto;
import com.swd.ljdw.function.pack.entity.pojo.ToClientCarFunction;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientCarFunctionDto;
import com.swd.ljdw.function.pack.entity.pojo.function.CarFunction;

import java.util.List;
import java.util.Set;

/**
 * @ClassName ClientCarFunctionService
 * @Author wuyz
 * @Date 2023/4/6 10:39
 **/
public interface CarFunctionService extends IService<CarFunction> {

    CarFunction getByCarId(Long carId);

    List<CarFunction> getByCarIds(List<Long> carIds);

    void setFunctionCache(CarLifeCycleEventDto carLifeCycleEvent);

    void clearFunctionCache(CarLifeCycleEventDto carLifeCycleEvent);

    void updateFunctionCache(Long carId, String funcCodeList);

    /**
     * 连表查询server_time
     * @param deviceId 设备Id
     * @param funcId 功能id
     * @return ClientCarFunctionDto
     */
    ClientCarFunctionDto selectUnionServerTime(Long deviceId, Long funcId);

    CarFunction getCarFunctionByCarIdAndFuncId(Long id, Long funcId);

}
