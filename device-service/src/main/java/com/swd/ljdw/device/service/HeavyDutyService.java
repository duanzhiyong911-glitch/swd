package com.swd.ljdw.device.service;


import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyBluetoothConfigReq;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyConfigReq;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyConfigVO;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyPageReq;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyPageVO;
import com.swd.ljdw.device.entity.heavyDuty.LatestVoltageVO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface HeavyDutyService {

    void setLoadConfiguration(HeavyDutyConfigReq req, TokenUser user);

    HeavyDutyConfigVO getLoadConfiguration(Long carId, TokenUser user);

    LatestVoltageVO getLatestVoltage(Long carId, TokenUser user, Integer dataTransmissionType);

    List<HeavyDutyPageVO> getList(HeavyDutyPageReq req, TokenUser user);

    Integer getCount(HeavyDutyPageReq req, TokenUser user);

    void export(HeavyDutyPageReq req, TokenUser user, HttpServletResponse response);

    void setLoadBluetoothConfiguration(HeavyDutyBluetoothConfigReq req, TokenUser user);
}
