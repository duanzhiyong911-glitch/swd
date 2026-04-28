package com.swd.ljdw.general.feign.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.alarm.RemoteCarFenceService;
import com.swd.ljdw.api.pojo.alarm.CarFenceRemoteQueryVo;
import com.swd.ljdw.api.pojo.alarm.RemoteCarFence;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.CarFence;
import com.swd.ljdw.general.feign.CarFenceService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */

@Slf4j
@Service
public class CarFenceServiceImpl implements CarFenceService {

    @Autowired
    private RemoteCarFenceService remoteCarFenceService;

    @Override
    public List<CarFence> getByIds (List<Long> carFenceIds) {
        // todo 告警服务
        if (CollectionUtils.isEmpty(carFenceIds)) {
            return Collections.emptyList();
        }
        CarFenceRemoteQueryVo            queryVo   = new CarFenceRemoteQueryVo().setCarFenceIds(carFenceIds);
        JsonResult<List<RemoteCarFence>> carFences = remoteCarFenceService.getCarFenceListByCarFenceIds(queryVo);
        return Optional
                .ofNullable(carFences.getData())
                .map(fence -> JSON.parseArray(JSON.toJSONString(fence), CarFence.class))
                .orElse(Collections.emptyList());
    }



}
