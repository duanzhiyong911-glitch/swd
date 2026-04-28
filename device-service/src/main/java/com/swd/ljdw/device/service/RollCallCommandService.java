package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.pojo.rollCall.*;

import java.util.List;

public interface RollCallCommandService {

    void pointNameCommandHandler(Long carId, TokenUser tokenUser, Boolean isFirstRequest);

    List<RollCallCarGroupVo> getRollCallGroups(RollCallGroupDto rollCallGroupDto, TokenUser tokenUser);

    List<RollCallGroupVo> getRollCallCars(RollCallCarsDto rollCallCarsDto, TokenUser tokenUser);

    RollCallBatchVo rollCallBatch(RollCallBatchDto rollCallBatchDto, TokenUser tokenUser);
}
