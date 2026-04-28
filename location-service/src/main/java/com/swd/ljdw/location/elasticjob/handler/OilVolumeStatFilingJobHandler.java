package com.swd.ljdw.location.elasticjob.handler;

import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.pojo.device.RemoteCarImeiDto;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.util.QueryPageUtil;
import com.swd.ljdw.location.entity.dto.business.OilStatTaskMsg;
import com.swd.ljdw.location.service.mq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 油量统计归档定时任务
 */
@Slf4j
@Component
public class OilVolumeStatFilingJobHandler {

    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private Environment environment;
    @Autowired
    private RemoteCarService carService;

    public void oilVolumeStatTask() {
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
        OilStatTaskMsg oilStatTaskMsg = new OilStatTaskMsg();
        oilStatTaskMsg.setStartTime(strStartTime);
        oilStatTaskMsg.setEndTime(strEndTime);
        oilVolumeStatTaskHandler(oilStatTaskMsg);
    }

    /**
     * 油量统计任务处理逻辑
     *
     * @param oilStatTaskMsg
     */
    public void oilVolumeStatTaskHandler(OilStatTaskMsg oilStatTaskMsg) {
        List<Integer> oilList = MachineTypeID.oilStatisticMachineType;

        Integer activeCount = carService.getActiveCountDeviceByMachineType(oilList);
        if (Objects.isNull(oilStatTaskMsg.getMapType())) {
            oilStatTaskMsg.setMapType(1);
        }
        if (activeCount < UserConstant.MAX_COUNT && activeCount > 0) {
            Map<String, Object> page = QueryPageUtil.getQueryPage(1, activeCount);
            page.put("machineTypeIds", oilList);
            List<RemoteCarImeiDto> carImeiDtos = carService.getActivateDeviceByMachineType(page);
            carImeiDtos.forEach(carImeiDto -> {
                if (MachineTypeID.oilStatisticMachineType.contains(carImeiDto.getMachineType())) {
                    oilStatTaskMsg.setImei(carImeiDto.getImei());
                    sendOilStatTask(oilStatTaskMsg);
                }
            });
        } else {
            //分批处理
            int times = activeCount / UserConstant.MAX_COUNT + 1;
            for (int i = 1; i <= times; i++) {
                Map<String, Object> page = QueryPageUtil.getQueryPage(i, UserConstant.MAX_COUNT);
                page.put("machineTypeIds", oilList);
                List<RemoteCarImeiDto> carImeiDtos = carService.getActivateDeviceByMachineType(page);
                carImeiDtos.forEach(carImeiDto -> {
                    if (MachineTypeID.oilStatisticMachineType.contains(carImeiDto.getMachineType())) {
                        oilStatTaskMsg.setImei(carImeiDto.getImei());
                        sendOilStatTask(oilStatTaskMsg);
                    }
                });
            }
        }
    }

    public void sendOilStatTask(OilStatTaskMsg oilStatTaskMsg) {
        if (Objects.isNull(oilStatTaskMsg.getMapType())) {
            oilStatTaskMsg.setMapType(1);
        }
        String imei = oilStatTaskMsg.getImei();
        try {
            mQProducer.sendOilStatTask(oilStatTaskMsg);
            log.info("imei:{},油量归档任务消息发送成功：{}", imei, oilStatTaskMsg);
        } catch (Exception e) {
            log.error("imei:{},油量归档失败：{}", imei, oilStatTaskMsg);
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
