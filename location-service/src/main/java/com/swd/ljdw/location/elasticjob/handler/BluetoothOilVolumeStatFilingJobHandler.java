package com.swd.ljdw.location.elasticjob.handler;

import com.swd.ljdw.api.feign.device.RemoteCarBluetoothService;
import com.swd.ljdw.api.pojo.location.api.CarBluetoothDTO;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.util.QueryPageUtil;
import com.swd.ljdw.location.entity.dto.business.BluetoothOilStatTaskMsg;
import com.swd.ljdw.location.service.mq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 油量统计归档定时任务
 */
@Slf4j
@Component
public class BluetoothOilVolumeStatFilingJobHandler {

    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private Environment environment;
    @Autowired
    private RemoteCarBluetoothService remoteCarBluetoothService;

    public void bluetoothOilVolumeStatTask() {
        // 格式化时间
        Date startTime = null;
        Date endTime = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String profiles = environment.getProperty("spring.profiles.active");
        if (profiles.equalsIgnoreCase(SysConstant.PROFILE_ABROAD)) {
            // 海外
            startTime = getSpecifiedTime(-1, 0, 0, 0);
            endTime = getSpecifiedTime(-1, 23, 59, 59);
        } else {
            // 国内
            startTime = getSpecifiedTime(-1, 16, 0, 0);
            endTime = getSpecifiedTime(0, 15, 59, 59);
        }
        String strStartTime = sdf.format(startTime);
        String strEndTime = sdf.format(endTime);
        BluetoothOilStatTaskMsg oilStatTaskMsg = new BluetoothOilStatTaskMsg();
        oilStatTaskMsg.setStartTime(strStartTime);
        oilStatTaskMsg.setEndTime(strEndTime);
        bluetoothOilVolumeStatTaskHandler(oilStatTaskMsg);
    }

    /**
     * 油量统计任务处理逻辑
     *
     * @param bluetoothOilStatTaskMsg
     */
    public void bluetoothOilVolumeStatTaskHandler(BluetoothOilStatTaskMsg bluetoothOilStatTaskMsg) {

        Long count = remoteCarBluetoothService.getEnableOilBluetoothCount();

        if (count < UserConstant.MAX_COUNT && count > 0) {
            Map<String, Object> page = QueryPageUtil.getQueryPage(1, count.intValue());
            List<CarBluetoothDTO> carImeiDtos = remoteCarBluetoothService.getOilBluetoothListByPage(page);
            Map<String, List<BluetoothOilStatTaskMsg.FuelTankInfo>> resultMap = carImeiDtos.stream()
                    .collect(Collectors.groupingBy(
                            CarBluetoothDTO::getImei,
                            Collectors.mapping(
                                    dto -> {
                                        BluetoothOilStatTaskMsg.FuelTankInfo info = new BluetoothOilStatTaskMsg.FuelTankInfo();
                                        info.setBizType(dto.getBizType());
                                        info.setMac(dto.getMac());
                                        return info;
                                    },
                                    Collectors.toList()
                            )
                    ));
            resultMap.forEach((imei, macs) -> {
                bluetoothOilStatTaskMsg.setImei(imei);
                bluetoothOilStatTaskMsg.setFuelTankInfos(macs);
                sendBluetoothOilStatTask(bluetoothOilStatTaskMsg);
            });
        } else {
            //分批处理
            int times = count.intValue() / UserConstant.MAX_COUNT + 1;
            for (int i = 1; i <= times; i++) {
                Map<String, Object> page = QueryPageUtil.getQueryPage(i, UserConstant.MAX_COUNT);
                List<CarBluetoothDTO> carImeiDtos = remoteCarBluetoothService.getOilBluetoothListByPage(page);
                Map<String, List<BluetoothOilStatTaskMsg.FuelTankInfo>> resultMap = carImeiDtos.stream()
                        .collect(Collectors.groupingBy(
                                CarBluetoothDTO::getImei,
                                Collectors.mapping(
                                        dto -> {
                                            BluetoothOilStatTaskMsg.FuelTankInfo info = new BluetoothOilStatTaskMsg.FuelTankInfo();
                                            info.setBizType(dto.getBizType());
                                            info.setMac(dto.getMac());
                                            return info;
                                        },
                                        Collectors.toList()
                                )
                        ));
                resultMap.forEach((imei, macs) -> {
                    bluetoothOilStatTaskMsg.setImei(imei);
                    bluetoothOilStatTaskMsg.setFuelTankInfos(macs);
                    sendBluetoothOilStatTask(bluetoothOilStatTaskMsg);
                });
            }
        }
    }

    public void sendBluetoothOilStatTask(BluetoothOilStatTaskMsg bluetoothOilStatTaskMsg) {
        if (Objects.isNull(bluetoothOilStatTaskMsg.getMapType())) {
            bluetoothOilStatTaskMsg.setMapType(1);
        }
        String imei = bluetoothOilStatTaskMsg.getImei();
        try {
            mQProducer.sendBluetoothOilStatTask(bluetoothOilStatTaskMsg);
            log.info("imei:{},蓝牙油量归档任务消息发送成功：{}", imei, bluetoothOilStatTaskMsg);
        } catch (Exception e) {
            log.error("imei:{},蓝牙油量归档失败：{}", imei, bluetoothOilStatTaskMsg);
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取指定时间
     *
     * @param offset 日期偏移量
     * @param hour   时
     * @param minute 分
     * @param second 秒
     * @return
     */
    public static Date getSpecifiedTime(Integer offset, Integer hour, Integer minute, Integer second) {
        // 获取当前日期的 Calendar 对象
        Calendar calendar = Calendar.getInstance();
        // 设置日期偏移量
        calendar.add(Calendar.DAY_OF_MONTH, offset);
        // 设置时分秒
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, second);
        Date date = calendar.getTime();
        return date;
    }

}
