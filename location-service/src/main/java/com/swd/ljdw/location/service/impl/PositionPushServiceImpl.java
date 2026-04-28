package com.swd.ljdw.location.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.constant.PosPushConstant;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.service.PositionPushService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.util.ACCUtil;
import com.swd.ljdw.location.util.NumberUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Service
@Slf4j
public class PositionPushServiceImpl implements PositionPushService {

    @Autowired
    private CarService carService;
    @Autowired
    private RedisService redisService;
    @Override
    public void positionPushHandler(Position position, String pushType) throws Exception {
        String posStr = JSONObject.toJSONString(position);
        //推送位置信息时，ACC需为点火状态
        if (PosPushConstant.PUSH_TYPE_POS.equals(pushType) && !ACCUtil.getSimpleAcc(position.getExData())) {
            log.info("推送危险车辆GPS数据，position：{}，ACC熄火状态，不推送", posStr);
            return;
        }
        //car表，获取车牌号
        CarDto dbCar = carService.getByImei(position.getImei());
        if (dbCar == null) {
            return;
        }

        Socket socket = null;
        try {
            // 向服务器发送连接请求
            String posMsg = toPosMsg(position, dbCar, pushType);
            log.debug("推送危险车辆GPS数据，position：{}，推送数据posMsg：{}", posStr, posMsg);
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
            log.info("推送危险车辆GPS数据，position：{}，返回结果：{}", posStr, result);
        } finally {
            if(Objects.nonNull(socket)) {
                socket.close();
            }
        }
    }

    private String toPosMsg(Position position, CarDto car, String pushType) {
        String pos = car.getCarNO() + "," +
                DateTimeUtil.UTCToCST(position.getPointDt(), DateTimeUtil.GENERAL_FORMAT,DateTimeUtil.FORMAT_SLASH)+","+
                pushType +
                ",0,A," +
                position.getLon() + "," +
                position.getLat() + "," +
                NumberUtils.numFormat((double) position.getSpeed(), 1) + "," +
                NumberUtils.numFormat((double) position.getAltitude(), 1) + "," +
                ",,,,,53477572," +
                redisService.increOne(RedisConstant.CAR_POS_PUSH_TO_TW_SER + position.getImei()) + ",\\r";
        return pos;
    }


}
