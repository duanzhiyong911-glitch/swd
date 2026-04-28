package com.swd.ljdw.location.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.device.RemoteCarBluetoothService;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.pojo.BluetoothPosition;
import com.swd.ljdw.location.constant.FuelTankTypeEnum;
import com.swd.ljdw.location.convertor.BluetoothPositionConvertor;
import com.swd.ljdw.location.entity.dto.business.BluetoothOilStatTaskMsg;
import com.swd.ljdw.location.entity.po.OilVolumeAnalysis;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.vo.OilVolumeAnalysisRes;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.mapper.tdengine.BluetoothPositionTdengineDao;
import com.swd.ljdw.location.service.OilVolumeAnalysisService;
import com.swd.ljdw.location.util.OilStatisticsHandler;
import com.swd.ljdw.location.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description OilStatTaskConsumer
 * @Author wangyi
 * @Date 2024-11-02
 */
@Service
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_BLUETOOTH_OIL_STAT_TASK,
        consumerGroup = RocketMQConstant.GROUP_BLUETOOTH_OIL_STAT_TASK)
public class BluetoothOilStatTaskConsumer implements RocketMQListener<String> {

    @Autowired
    private OilVolumeAnalysisService oilVolumeAnalysisService;
    @Autowired
    private OilStatisticsHandler oilStatisticsHandler;
    @Autowired
    private CarService carService;
    @Autowired
    private BluetoothPositionTdengineDao bluetoothPositionTdengineDao;
    @Autowired
    private RemoteCarBluetoothService remoteCarBluetoothService;

    @Override
    public void onMessage(String msg) {
        log.info("oil_stat_task接收到消息:{}", msg);
        try {
            if (StringUtils.isBlank(msg)) {
                return;
            }
            BluetoothOilStatTaskMsg data = JSON.parseObject(msg, BluetoothOilStatTaskMsg.class);
            String imei = data.getImei();

            CarDto car = carService.getByImei(imei);
            if (Objects.isNull(car)) {
                log.error("蓝牙 油量归档失败 车辆不存在! imei:{}", imei);
                return;
            }
            if (StringUtil.isBlank(data.getImei()) || StringUtil.isBlank(data.getStartTime()) || StringUtil.isBlank(data.getEndTime()) || CollectionUtils.isEmpty(data.getFuelTankInfos())) {
                log.error("蓝牙 油量归档统计失败,数据格式异常：{}", msg);
                return;
            }
            List<BluetoothOilStatTaskMsg.FuelTankInfo> fuelTankInfos = data.getFuelTankInfos();
            List<String> macs = fuelTankInfos.stream().map(BluetoothOilStatTaskMsg.FuelTankInfo::getMac).collect(Collectors.toList());
            Map<Integer, String> bizTypeMacMap = fuelTankInfos.stream().collect(Collectors.toMap(BluetoothOilStatTaskMsg.FuelTankInfo::getBizType, BluetoothOilStatTaskMsg.FuelTankInfo::getMac));
            String auxMac = bizTypeMacMap.get(BluetoothBizType.AUXILIARY_FUEL_TANK.getType());
            String mainMac = bizTypeMacMap.get(BluetoothBizType.MAIN_FUEL_TANK.getType());

            HashMap<String, Object> map = new HashMap<>();
            map.put("macs", getArrayListMacString(macs));
            map.put("startTime", data.getStartTime());
            map.put("endTime", data.getEndTime());
            map.put("imei", data.getImei());
            // 查询蓝牙定位信息
            List<BluetoothPosition> byMacAndTime = bluetoothPositionTdengineDao.getByMacsAndTime(map);
            Map<String, List<BluetoothPosition>> posList = byMacAndTime.stream()
                    .peek(bluetoothPosition -> {
                        if (bluetoothPosition.getMac().equals(mainMac)) {
                            bluetoothPosition.setFuelTankType(FuelTankTypeEnum.MAIN_FUEL_TANK.getType());
                        } else {
                            bluetoothPosition.setFuelTankType(FuelTankTypeEnum.DROP_TANKS.getType());
                        }
                    }).collect(Collectors.groupingBy(BluetoothPosition::getMac));
            List<BluetoothPosition> auxPositions = posList.get(auxMac);
            List<BluetoothPosition> mainPositions = posList.get(mainMac);
            List<BluetoothPosition> bluetoothPositions = oilStatisticsHandler.bluetoothMainAndAuxiliaryTanksAreCombined(mainPositions, auxPositions);
            List<Position> positions = BluetoothPositionConvertor.INSTANCE.toPositionList(bluetoothPositions);
            // 筛出油量统计数据
            OilVolumeAnalysisRes oilVolumeRes = oilStatisticsHandler.getOilVolumeAnalyses(positions, car);
            List<OilVolumeAnalysis> refuelingInterval = oilVolumeRes.getCurCollect();
            if (CollectionUtils.isEmpty(refuelingInterval)) {
                log.info("无定位点，蓝牙 油量归档统计成功：{}", msg);
                return;
            }
            boolean res = oilVolumeAnalysisService.saveBatch(refuelingInterval);
            if (res) {
                log.info("蓝牙 油量归档统计成功：{}", msg);
            } else {
                log.error("蓝牙 油量归档统计失败：{}", msg);
            }
        } catch (Exception e) {
            log.error("蓝牙 oil_stat_task消费异常,消息:{}", msg, e);
        }
    }

    /**
     * 构造字符串
     */
    private String getArrayListMacString(List<String> paramList) {
        StringBuffer result = new StringBuffer();
        for (int i = 0, length = paramList.size(); i < length; i++) {
            result.append("'" + "mac_bluetooth_" + paramList.get(i).toLowerCase() + "'");
            if (i != (length - 1)) {
                result.append(",");
            }
        }
        return result.toString();
    }
}
