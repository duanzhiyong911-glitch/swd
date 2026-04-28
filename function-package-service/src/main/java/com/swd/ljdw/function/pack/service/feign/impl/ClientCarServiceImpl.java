package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteClientCarService;
import com.swd.ljdw.function.pack.service.feign.ClientCarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zcone
 */
@Service
public class ClientCarServiceImpl implements ClientCarService {

    @Autowired
    private RemoteClientCarService remoteClientCarService;

    @Override
    public void selectCarService(String time) {
        remoteClientCarService.selectCarService(time);
    }

}
