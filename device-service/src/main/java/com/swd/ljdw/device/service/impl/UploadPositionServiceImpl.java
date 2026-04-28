package com.swd.ljdw.device.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.po.PhonePosition;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.Device;
import com.swd.ljdw.device.service.DeviceService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.UploadPositionService;
import com.swd.ljdw.device.service.mq.MQProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author yanzu
 * @description 上传位置信息
 * @create 2023-06-26 14:24
 **/
@Service
public class UploadPositionServiceImpl implements UploadPositionService {

    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private RedisService redisService;

    @Override
    public void uploadPosition(PhonePosition position, ToClientUser toClientUser) {
        if (StrUtil.isEmpty(position.getImei())) {
            Device device = deviceService.selectPhoneByUserId(toClientUser.getUserId());
            if (Objects.nonNull(device)) {
                position.setImei(device.getImei());
                String tokenId = RedisConstant.REDIS_TOKEN_CLIENT_USER + toClientUser.getUserId();
                String s = redisService.get(tokenId);
                if (StrUtil.isNotEmpty(s)) {
                    JSONObject object = new JSONObject(s);
                    String imei = (String) object.get("imei");
                    if (StrUtil.isEmpty(imei)) {
                        object.putOnce("imei", device.getImei());
                        //更新缓存
                        redisService.add(tokenId, JSON.toJSONString(object), RedisConstant.REDIS_TOKEN_SEC);
                    }
                }
            }
        }
        mqProducer.sendPhonePositionMsg(RocketMQConstant.TOPIC_CLIENT_PHONE_POSITION, JSONUtil.toJsonStr(position), position.getImei());
    }

}
