package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionServerTime;
import com.swd.ljdw.function.pack.mapper.core.ClientFunctionServerTimeMapper;
import com.swd.ljdw.function.pack.service.ClientFunctionServerTimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @ClassName ClientFunctionServerTimeServiceImpl
 * @Author wuyz
 * @Date 2023/6/15 17:19
 **/
@Service
public class ClientFunctionServerTimeServiceImpl extends ServiceImpl<ClientFunctionServerTimeMapper, ClientFunctionServerTime> implements ClientFunctionServerTimeService {

    @Autowired
    private ClientFunctionServerTimeMapper clientFunctionServerTimeMapper;

    @Override
    public List<ClientFunctionServerTime> selectByDeviceId(Long deviceId, Long funcId) {
        return clientFunctionServerTimeMapper.selectByDeviceId(deviceId, funcId);
    }

}
