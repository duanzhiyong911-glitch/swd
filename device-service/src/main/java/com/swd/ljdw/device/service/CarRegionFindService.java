package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.res.CarGroupFind;
import com.swd.ljdw.device.entity.pojo.CarFrontierData;
import com.swd.ljdw.device.entity.pojo.vo.CarRegionFindVO;

import java.util.List;

public interface CarRegionFindService {
    CarGroupFind carFind(CarRegionFindVO carRegionFindVO, TokenUser tokenUser);

    /**
     * 云南边境数据推送第三方接口
     *
     * @return CarFrontierData
     */
    List<CarFrontierData> frontierApi();
}
