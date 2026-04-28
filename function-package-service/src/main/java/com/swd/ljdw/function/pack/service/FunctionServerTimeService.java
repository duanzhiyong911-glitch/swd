package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionServerTime;

import java.util.List;
import java.util.Set;

/**
 * @ClassName ClientFunctionServerTimeService
 * @Author wuyz
 * @Date 2023/6/15 15:31
 **/
public interface FunctionServerTimeService extends IService<ClientFunctionServerTime> {

    /**
     * 查询功能+服务时间
     *
     * @param carId 设备Id
     * @param funcId   服务Id
     * @param dateTime 时间
     * @return 功能服务时长表Id
     */
    Long selectServiceExpire(Long carId, Long funcId, String dateTime);

    /**
     * 更新好友关联状态
     * @param carId
     */
    void updateRelateStatus(Long carId);

    List<Long> selectEffectiveDevice(Set<Long> carIds, Long funcId, String dateTime);

}
