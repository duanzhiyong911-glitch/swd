package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionServerTime;

import java.util.List;

/**
 * @ClassName ClientFunctionServerTimeService
 * @Author wuyz
 * @Date 2023/6/15 15:31
 **/
public interface ClientFunctionServerTimeService extends IService<ClientFunctionServerTime> {

    List<ClientFunctionServerTime> selectByDeviceId(Long deviceId, Long funcId);

}
