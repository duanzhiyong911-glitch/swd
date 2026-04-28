package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.req.DoorContactConfigReq;
import com.swd.ljdw.device.entity.dto.res.DoorContactConfigRes;

/**
 * @author lrk
 * @date 2025/11/26
 */
public interface DoorContactManageService {

    DoorContactConfigRes getDoorContactConfig(DoorContactConfigReq doorContactConfigReq);

}
