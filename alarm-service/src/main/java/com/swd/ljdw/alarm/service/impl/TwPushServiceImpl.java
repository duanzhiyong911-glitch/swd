package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.constant.PosPushConstant;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.TwPushService;
import com.swd.ljdw.alarm.util.ACCUtil;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.NumberUtils;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.commons.constant.RedisConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Slf4j
@Service
public class TwPushServiceImpl implements TwPushService {

    @Autowired
    private DeviceService deviceService;
    @Autowired
    private RedisUtils redisUtils;

    @Override
    public void positionPushHandler(PositionDto position, String pushType) throws Exception {
        //推送位置信息时，ACC需为点火状态
        if (PosPushConstant.PUSH_TYPE_POS.equals(pushType) && !ACCUtil.getSimpleAcc(position.getExData())) {
            log.info("推送危险车辆GPS数据，position：{}，ACC熄火状态，不推送", JSONObject.toJSONString(position));
            return;
        }
        //car表，获取车牌号
        RemoteCarResDto dbCar = deviceService.getByImei(position.getImei());
        if (dbCar == null) {
            return;
        }

        Socket socket = null;
        try {
            // 向服务器发送连接请求
            String posMsg = toPosMsg(position, dbCar, pushType);
            log.debug("推送危险车辆GPS数据，position：{}，推送数据posMsg：{}", JSONObject.toJSONString(position), posMsg);
            socket = new Socket(PosPushConstant.domain, PosPushConstant.port);
            // 设置超时时长为10s
            socket.setSoTimeout(10 * 1000);
            OutputStream outStream = socket.getOutputStream();
            outStream.write(posMsg.getBytes(StandardCharsets.UTF_8));
            socket.shutdownOutput();

            InputStream inStream = socket.getInputStream();

            byte[] bytes = new byte[1024];
            int len;
            StringBuilder result = new StringBuilder();
            while ((len = inStream.read(bytes)) != -1) {
                //注意指定编码格式，发送方和接收方一定要统一，建议使用UTF-8
                result.append(new String(bytes, 0, len, StandardCharsets.UTF_8));
            }
            log.info("推送危险车辆GPS数据，position：{}，返回结果：{}", JSONObject.toJSONString(position), result.toString());
        } finally {
            if(Objects.nonNull(socket)) {
                socket.close();
            }
        }
    }

    private String toPosMsg(PositionDto position, RemoteCarResDto car, String pushType) {
        return car.getCarNO() + "," +
                DateTimeUtil.UTCToCST(position.getPointDt(), DateTimeUtil.GENERAL_FORMAT,DateTimeUtil.FORMAT_SLASH)+","+
                pushType +
                ",0,A," +
                position.getLon() + "," +
                position.getLat() + "," +
                NumberUtils.numFormat((double) position.getSpeed(), 1) + "," +
                NumberUtils.numFormat((double) position.getAltitude(), 1) + "," +
                ",,,,,53477572," +
                redisUtils.incr(RedisConstant.CAR_POS_PUSH_TO_TW_SER + position.getImei(), 1L) + ",\\r";
    }
}
