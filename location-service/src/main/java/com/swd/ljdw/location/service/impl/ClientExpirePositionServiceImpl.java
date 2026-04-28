package com.swd.ljdw.location.service.impl;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.constant.FunctionIdConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.entity.po.ClientExpirePosition;
import com.swd.ljdw.location.entity.po.ClientFunctionServerTime;
import com.swd.ljdw.location.entity.po.ClientUserRelate;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.feign.dto.DeviceDto;
import com.swd.ljdw.location.feign.service.ClientFunctionServerTimeService;
import com.swd.ljdw.location.feign.service.ClientUserRelateService;
import com.swd.ljdw.location.feign.service.DeviceService;
import com.swd.ljdw.location.mapper.loc.ClientExpirePositionDao;
import com.swd.ljdw.location.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Jaffer
 */
@Service
public class ClientExpirePositionServiceImpl extends ServiceImpl<ClientExpirePositionDao, ClientExpirePosition> implements ClientExpirePositionService {
    @Autowired
    private ClientUserRelateService clientUserRelateService;
    @Autowired
    private ClientFunctionServerTimeService clientFunctionServerTimeService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private ClientExpirePositionDao clientExpirePositionDao;
    @Autowired
    private RedisService redisService;
    @Override
    public ClientExpirePosition getPosition(Long userId, Long targetUserId) {
        ClientExpirePosition clientExpirePosition = new ClientExpirePosition();
        ClientUserRelate clientUserRelate = clientUserRelateService.selectByUserIdAndTargetUserId(userId, targetUserId);
        Long selectUserId;
        if (clientUserRelate.getInitiator() == 1) {
            //查询当前用户的好友关联服务是否到期
            selectUserId = userId;
        } else {
            //查询目标用户的好友关联服务是否到期
            selectUserId = targetUserId;
        }
        DeviceDto device = deviceService.selectPhoneByUserId(selectUserId);
        List<ClientFunctionServerTime> clientFunctionServerTimes = clientFunctionServerTimeService.selectByDeviceId(device.getId(), FunctionIdConstant.phone_service_relate);
        if(clientFunctionServerTimes.isEmpty()){
            clientExpirePosition = clientExpirePositionDao.selectByRelateId(clientUserRelate.getId());
           return clientExpirePosition;
        }
        ClientFunctionServerTime clientFunctionServerTime = clientFunctionServerTimes.get(0);
        if(DateUtil.between(clientFunctionServerTime.getExpireTime(), DateTimeUtil.getUTCDate(), DateUnit.SECOND) > 0){
            //未过期，返回最新位置信息
            String pos = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + device.getImei(), RedisConstant.REDIS_TER_LAST_POS);
            Position position = JSON.parseObject(pos, Position.class);
            clientExpirePosition.setExpireLastLon(position.getLon());
            clientExpirePosition.setExpireLastLat(position.getLat());
        }else{
            //已过期，返回最后一个位置信息
            clientExpirePosition = clientExpirePositionDao.selectByRelateId(clientUserRelate.getId());
        }
        return clientExpirePosition;
    }

    @Override
    public Integer logicDeleteByRelateIds(List<Long> relateIds) {
        return clientExpirePositionDao.logicDeleteByRelateIds(relateIds);
    }

    @Override
    public ClientExpirePosition selectByRelateId(Long userRelateId) {
        return clientExpirePositionDao.selectByRelateId(userRelateId);
    }

}
