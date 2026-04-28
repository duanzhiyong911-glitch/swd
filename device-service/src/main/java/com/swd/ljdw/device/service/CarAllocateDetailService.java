package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.req.CarAllocateDetailReq;
import com.swd.ljdw.device.entity.dto.res.CarAllocateDetailDto;

/**
 * @author LSY
 * @since 2024/3/26
 */
public interface CarAllocateDetailService {
    IPage<CarAllocateDetailDto> getList(TokenUser tokenUser, CarAllocateDetailReq req);
}
