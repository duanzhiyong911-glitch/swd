package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.req.CarAllocateReq;
import com.swd.ljdw.device.entity.po.CarAllocate;

/**
 * @author LSY
 * @since 2024/3/26
 */
public interface CarAllocateService {
    IPage<CarAllocate> getList(TokenUser tokenUser, CarAllocateReq req);

    void asyncHandleAndSave(CarAllocate carAllocate);

    void handleAndSave(CarAllocate carAllocate);
}
