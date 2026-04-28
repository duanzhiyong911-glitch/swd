package com.swd.ljdw.location.consumer.service;

import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.vo.BluetoothInfoVo;
import com.swd.ljdw.location.entity.vo.CarInfoVo;

public interface GwBluetoothPositionService {

    void positionHandleProcess(GwPosition positions, CarInfoVo carInfoVo, BluetoothInfoVo carBluetoothInfoVo);

    void positionHandle(GwPosition position);
}
