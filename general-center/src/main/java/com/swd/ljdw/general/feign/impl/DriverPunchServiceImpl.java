package com.swd.ljdw.general.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteDriverPunchService;
import com.swd.ljdw.api.pojo.user.driverpunch.RemoteDriverPunchDTO;
import com.swd.ljdw.api.pojo.user.driverpunch.RemoteDriverPunchStaDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.DriverPunchStaVO;
import com.swd.ljdw.general.entity.pojo.DriverPunchVO;
import com.swd.ljdw.general.entity.pojo.RemoteDriverPunchVO;
import com.swd.ljdw.general.feign.DriverPunchService;
import com.swd.ljdw.general.util.BeanUtil;
import com.swd.ljdw.user.entity.pojo.RemoteDriverPunchStaVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class DriverPunchServiceImpl implements DriverPunchService {

    @Autowired
    private RemoteDriverPunchService remoteDriverPunchService;

    @Override
    public List<DriverPunchVO> punchDetailByCarId(List<Long> carIdList, Date startTime, Date endTime, Integer mapType) {
        RemoteDriverPunchDTO dto = new RemoteDriverPunchDTO(carIdList, startTime, endTime, mapType);
        JsonResult<List<RemoteDriverPunchVO>> jsonResult = remoteDriverPunchService.punchDetailByCarId(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, DriverPunchVO.class))
                .orElse(null);
    }

    @Override
    public List<DriverPunchStaVO> punchStaByCarId(List<Long> carIdList, Date startTime, Date endTime, Integer mapType, TokenUser user) {
        RemoteDriverPunchStaDTO dto = new RemoteDriverPunchStaDTO(carIdList, startTime, endTime, mapType, user);
        JsonResult<List<RemoteDriverPunchStaVO>> jsonResult = remoteDriverPunchService.punchStaByCarId(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, DriverPunchStaVO.class))
                .orElse(null);
    }

}
