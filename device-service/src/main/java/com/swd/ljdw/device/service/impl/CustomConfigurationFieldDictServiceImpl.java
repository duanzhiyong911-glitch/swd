package com.swd.ljdw.device.service.impl;

import cn.hutool.core.util.StrUtil;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.device.RemoteMonitorCarsVo;
import com.swd.ljdw.base.core.util.VersionUtil;
import com.swd.ljdw.commons.constant.ClientTypeConstant;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.*;
import com.swd.ljdw.commons.pojo.translate.AccStatusTableTras;
import com.swd.ljdw.commons.pojo.CustomFieldInfo;
import com.swd.ljdw.commons.util.NormalizeTransUtil;
import com.swd.ljdw.device.constant.CarExpiredConstant;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorCarsVo;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorGroupVo;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorStatusVo;
import com.swd.ljdw.device.enums.TreeCarStatusEnum;
import com.swd.ljdw.device.service.CustomConfigurationFieldDictService;
import com.swd.ljdw.device.service.LanguageTransService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.util.ExDataUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/12/12
 */
@Slf4j
@Service
public class CustomConfigurationFieldDictServiceImpl implements CustomConfigurationFieldDictService, InitializingBean {

    @Value("${version-control.custom-field-app-version:5.13.0}")
    private String appVersionConfig;

    private Map<String, String> transCache;

    @Autowired
    private LanguageTransService languageTransService;

    @Resource
    private MachineTypeService machineTypeService;

    @Override
    public void afterPropertiesSet() throws Exception {
        transCache = new HashMap<>();
        List<Integer> transCodes = Lists.newArrayList();
        transCodes.addAll(PointTypeTranslate.TRANS_CODE_LIST);
        transCodes.addAll(AccStatusTableTras.TRANS_CODE_LIST);
        transCodes.addAll(MemoryStatusEnum.TRANS_CODE_LIST);
        transCodes.addAll(DoorStatusEnum.TRANS_CODE_LIST);
        transCodes.addAll(AirConditionStatusEnum.TRANS_CODE_LIST);
        transCodes.addAll(SignalLevelEnum.TRANS_CODE_LIST);
        transCodes.addAll(ChargingModeEnum.TRANS_CODE_LIST);
        transCodes.addAll(OilElectricityStatusEnum.TRANS_CODE_LIST);
        transCodes.addAll(SatelliteCommunicationStatusEnum.TRANS_CODE_LIST);
        transCodes.addAll(TerminalChargingStatusEnum.TRANS_CODE_LIST);
        transCodes.addAll(MachineTypeEnum.getTransCodeList());
        for (String lang : LangConstant.allLanCodes) {
            Map<Integer, String> translateResult = languageTransService.translate(TranslationTypeEnum.OTHER, transCodes, lang);
            translateResult.forEach((k, v) -> transCache.put(buildTransKey(lang, k), v));
        }
    }

    @Override
    public boolean checkFillCustomInfoList(String clientType, String appVersion) {
        if (StringUtils.equalsIgnoreCase(ClientTypeConstant.IOS, clientType) || StringUtils.equalsIgnoreCase(ClientTypeConstant.ANDROID, clientType)) {
            return VersionUtil.match(String.format(VersionUtil.SAAS_IOS_VERSION, appVersionConfig), appVersion);
        } else if (StringUtils.equalsIgnoreCase(ClientTypeConstant.PC, clientType)) {
            return true;
        }
        return false;
    }

	@Override
	public void fillSingleCarCustomInfo (RemoteMonitorCarsVo monitorCar, String lang) {
        // 如果设备已过期，则不填充展示
        if (Objects.isNull(monitorCar) || CarExpiredConstant.CAR_EXPIRED_YES.equals(monitorCar.getServiceState())
                || (Objects.nonNull(monitorCar.getActive()) && TreeCarStatusEnum.UN_STATUS.getCode().equals(monitorCar.getActive()))) {
            return;
        }
		List<CustomFieldInfo> customFieldInfoList = Lists.newArrayList();
		// sim和iccid
		fillSimAndIccidAndImei(customFieldInfoList, monitorCar.getSimNO(), monitorCar.getIccid(), monitorCar.getImei(),monitorCar.getCarNO());
		// 今日里程、总里程
		fillMileage(customFieldInfoList);
		// 填写设备类型，设备型号信息
		fillMachineType(customFieldInfoList, monitorCar.getMachineType(), lang);

		if(Objects.nonNull(monitorCar.getCarStatus())){
			// 定位时间、信号时间
			fillPointTimeAndHeartTime(customFieldInfoList, monitorCar.getCarStatus().getPointTime(), monitorCar.getCarStatus().getHeartTime(),monitorCar.getCarStatus().getPointType());
			// 定位方式
			fillPointType(customFieldInfoList, monitorCar.getCarStatus().getPointType(), lang);
			// ACC
			fillAcc(customFieldInfoList, monitorCar.getCarStatus().getAccStatus(), monitorCar.getCarStatus().getAccTime(), lang);

			fillLongitudeAndLatitude(customFieldInfoList, monitorCar.getCarStatus().getLon(), monitorCar.getCarStatus().getLat());
			if (StringUtils.isNotBlank(monitorCar.getCarStatus().getExData())) {
				//处理拓展数据
				handleExtendData(monitorCar.getCarStatus().getExData(), customFieldInfoList, lang);
			}
			//处理断油电状态，和前端判定逻辑保持一致
			//判断设备online=0离线，以及carStatus.status=12则为断油电
			fillOilElectricity2(customFieldInfoList, monitorCar.getCarStatus().getOnline(), monitorCar.getCarStatus().getStatus(), monitorCar.getCarStatus().getExData(), lang);
		}
		monitorCar.setCustomInfoList(customFieldInfoList);
	}

	private void handleExtendData (String exData, List<CustomFieldInfo> customFieldInfoList, String lang) {

		Map<String, String> exDataMap = ExDataUtil.getExDataMap(exData);
		// 电压
		fillVoltage(customFieldInfoList, exDataMap);
		// 主油量、副油量
		fillOil(customFieldInfoList, exDataMap);
		// 温度
		fillTemperature(customFieldInfoList, exDataMap);
		// 电阻
		fillResistance(customFieldInfoList, exDataMap);
		// 湿度
		fillHumidity(customFieldInfoList, exDataMap);
		// TF卡
		fillTfCard(customFieldInfoList, exDataMap, lang);
		// 车门
		fillDoorStatus(customFieldInfoList, exDataMap, lang);
		// 空调
		fillAirConditionerStatus(customFieldInfoList, exDataMap, lang);
		// 载重
		fillHeavyDuty(customFieldInfoList, exDataMap);
		// 门磁
		fillDoorContact(customFieldInfoList, exDataMap, lang);
		// 信号强度等级
		fillSignalLevel(customFieldInfoList, exDataMap, lang);
		// 充电方式
		fillChargeMode(customFieldInfoList, exDataMap, lang);
		// 卫星数量、卫星信号
		fillSatelliteInfo(customFieldInfoList, exDataMap);
		// 电池电量
		fillBatteryPower(customFieldInfoList, exDataMap, lang);
		// 卫星模组id
		fillSatelliteModId(customFieldInfoList, exDataMap,lang);
	}


    @Override
    public void fillCustomInfoList(List<MonitorGroupVo> monitorGroupVoList, String lang, String clientType) {
        if (CollectionUtils.isEmpty(monitorGroupVoList)) {
            return;
        }

        lang = NormalizeTransUtil.normalizeLang(lang);
        try {
            for (MonitorGroupVo monitorGroupVo : monitorGroupVoList) {
                if (CollectionUtils.isEmpty(monitorGroupVo.getMonitorCarsVoList())) {
                    continue;
                }

                for (MonitorCarsVo monitorCarsVo : monitorGroupVo.getMonitorCarsVoList()) {
                    //如果是pc端，且设备已过期、未激活，则不填充展示
                    if (isSkip(clientType, monitorCarsVo.getServiceState(), monitorCarsVo.getActive())) {
                        continue;
                    }

                    List<CustomFieldInfo> customFieldInfoList = Lists.newArrayList();
                    // sim和iccid
	                fillSimAndIccidAndImei(customFieldInfoList, monitorCarsVo.getSimNO(), monitorCarsVo.getIccid(), monitorCarsVo.getImei(), monitorCarsVo.getCarNO());
                    // 今日里程、总里程
                    fillMileage(customFieldInfoList);
                    // 填写设备类型，设备型号信息
                    fillMachineType(customFieldInfoList, monitorCarsVo.getMachineType(), lang);

                    if (Objects.nonNull(monitorCarsVo.getCarStatus())) {
                        MonitorStatusVo carStatus = monitorCarsVo.getCarStatus();
                        // 定位时间、信号时间
	                    fillPointTimeAndHeartTime(customFieldInfoList, carStatus.getPointTime(), carStatus.getHeartTime(), carStatus.getPointType());
                        // 定位方式
                        fillPointType(customFieldInfoList, carStatus.getPointType(), lang);
                        // ACC
                        fillAcc(customFieldInfoList, carStatus.getAccStatus(), carStatus.getAccTime(), lang);
                        // 经度、纬度
                        fillLongitudeAndLatitude(customFieldInfoList, carStatus.getLon(), carStatus.getLat());

                        if (StringUtils.isNotBlank(carStatus.getExData())) {
                            // 处理拓展数据
                            handleExtendData(carStatus.getExData(), customFieldInfoList, lang);
                        }

                        //处理断油电状态，和前端判定逻辑保持一致
                        //判断设备online=0离线，以及carStatus.status=12则为断油电
                        fillOilElectricity2(customFieldInfoList, monitorCarsVo.getCarStatus().getOnline(), monitorCarsVo.getCarStatus().getStatus(), monitorCarsVo.getCarStatus().getExData(), lang);
                    }
                    monitorCarsVo.setCustomInfoList(customFieldInfoList);
                }
            }
        } catch (Exception e) {
            log.error("fillCustomInfoList error, caused by", e);
        }
    }

    private static boolean isSkip (String clientType, Integer serviceState, Integer active) {

        return ((Objects.nonNull(serviceState) && CarExpiredConstant.CAR_EXPIRED_YES.equals(serviceState))
                || (Objects.nonNull(active) && TreeCarStatusEnum.UN_STATUS.getCode().equals(active)))
                && StringUtils.equalsIgnoreCase(ClientTypeConstant.PC, clientType);
    }

    private void fillSatelliteModId(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap, String lang) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.SATELLITE_MODULE_ID))) {
            Integer transCode = SatelliteCommunicationStatusEnum.getTransCodeByType(SatelliteCommunicationStatusEnum.SATELLITE_COMMUNICATIONS.getType());
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.COMMUNICATION_MODE, transCache.get(buildTransKey(lang, transCode))));
        }else {
            Integer transCode = SatelliteCommunicationStatusEnum.getTransCodeByType(SatelliteCommunicationStatusEnum.CELLULAR_NETWORKS.getType());
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.COMMUNICATION_MODE, transCache.get(buildTransKey(lang, transCode))));
        }
    }

    private void fillLongitudeAndLatitude (List<CustomFieldInfo> customFieldInfoList, Double lon, Double lat) {
        // 经度
        if (Objects.nonNull(lon) && Objects.nonNull(lat)) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.LONGITUDE_AND_LATITUDE, String.format("%s,%s", lon, lat)));
        }
    }

    private void fillMachineType (List<CustomFieldInfo> customFieldInfoList, Integer machineTypeId, String lang) {

        MachineType machineType = machineTypeService.getByMachineTypeId(machineTypeId);
        if (Objects.nonNull(machineType)) {
            //设备型号
            if (StringUtils.isNotBlank(machineType.getMachineTypeName())) {
                customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.MACHINE_MODEL, machineType.getMachineTypeName()));
            }
            //设备类型
            if (Objects.nonNull(machineType.getWireless())) {
                Integer machineTransCode = MachineTypeEnum.getTransCodeByType(machineType.getWireless());
                customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.MACHINE_TYPE, transCache.get(buildTransKey(lang, machineTransCode))));
            }

        }
    }

    private void fillOilElectricity2 (List<CustomFieldInfo> customFieldInfoList, Integer online, String status, String exData, String lang) {
        Optional<String> oilElectricityStatus = StrUtil.split(status,":").stream().filter(s->StringUtils.equals(s,"12")).findFirst();
        //首先默认取和前端一样的判定逻辑判定
        if (Objects.nonNull(online) && online == 0 && oilElectricityStatus.isPresent()) {
            Integer oilTransCode = OilElectricityStatusEnum.getTransCodeByType(PositionEumDef.EXT_OIL_ELECTRICITY_OFF);
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.OIL_ELECTRICITY_STATUS, transCache.get(buildTransKey(lang, oilTransCode))));
        } else {
            //否则取拓展数据中的油电状态(兜底)
            if (StringUtils.isNotBlank(exData)) {
                Map<String, String> exDataMap = ExDataUtil.getExDataMap(exData);
                fillOilElectricity(customFieldInfoList, exDataMap, lang);
            }
        }
    }

    private void fillOilElectricity(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap, String lang) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.EXT_OIL_ELECTRICITY_STATUS))) {
            Integer transCode = OilElectricityStatusEnum.getTransCodeByType(exDataMap.get(PositionEumDef.EXT_OIL_ELECTRICITY_STATUS));
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.OIL_ELECTRICITY_STATUS, transCache.get(buildTransKey(lang, transCode))));
        }
    }

    private void fillBatteryPower(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap, String lang) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.Ext_Power_Percent))) {
            String value = exDataMap.get(PositionEumDef.Ext_Power_Percent) + "%";
            String terminalChargingStatus = exDataMap.get(PositionEumDef.EXT_TERMINAL_CHARGING_STATUS);
            if (StringUtils.isNotBlank(terminalChargingStatus)) {
                Integer transCode = TerminalChargingStatusEnum.getTransCodeByType(terminalChargingStatus);
                value = value + "(" + transCache.get(buildTransKey(lang, transCode)) + ")";
            }
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.BATTERY_POWER, value));
        }
    }

    private void fillSatelliteInfo(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.GNSS_SATELLITE_CNT))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.SATELLITE_COUNT, exDataMap.get(PositionEumDef.GNSS_SATELLITE_CNT)));
        }
        if (Objects.nonNull(exDataMap.get(PositionEumDef.GPS_SATELLITE_AVG))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.GPS_SATELLITE_SIGNAL, exDataMap.get(PositionEumDef.GPS_SATELLITE_AVG) + "dBm"));
        }
        if (Objects.nonNull(exDataMap.get(PositionEumDef.BDS_SATELLITE_AVG))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.BDS_SATELLITE_SIGNAL, exDataMap.get(PositionEumDef.BDS_SATELLITE_AVG) + "dBm"));
        }
        if (Objects.nonNull(exDataMap.get(PositionEumDef.GLONASS_SATELLITE_AVG))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.GLO_SATELLITE_SIGNAL, exDataMap.get(PositionEumDef.GLONASS_SATELLITE_AVG) + "dBm"));
        }
        if (Objects.nonNull(exDataMap.get(PositionEumDef.GALILEO_SATELLITE_AVG))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.GLS_SATELLITE_SIGNAL, exDataMap.get(PositionEumDef.GALILEO_SATELLITE_AVG) + "dBm"));
        }
    }

    private void fillSignalLevel(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap, String lang) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.GMS_SIGNAL_LEVEL))) {
            Integer transCode = SignalLevelEnum.getTransCodeByType(Integer.valueOf(exDataMap.get(PositionEumDef.GMS_SIGNAL_LEVEL)));
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.SIGNAL_STATIS, transCache.get(buildTransKey(lang, transCode))));
        }
    }

    private void fillChargeMode(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap, String lang) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.EXT_CHARGING_MODE))) {
            String chargingMode = exDataMap.get(PositionEumDef.EXT_CHARGING_MODE);
            if (!StringUtils.equals(chargingMode, ChargingModeEnum.DEFAULT.getType())) {
                Integer transCode = ChargingModeEnum.getTransCodeByType(chargingMode);
                customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.CHARGING_MODE, transCache.get(buildTransKey(lang, transCode))));
            }
        }
    }

    private void fillDoorContact(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap, String lang) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.DOOR_CONTACT_1_STATE))) {
            Integer transCode = DoorStatusEnum.getTransCodeByType(Integer.valueOf(exDataMap.get(PositionEumDef.DOOR_CONTACT_1_STATE)));
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.DOOR_CONTACT_1, transCache.get(buildTransKey(lang, transCode))));
        }
        if (Objects.nonNull(exDataMap.get(PositionEumDef.DOOR_CONTACT_2_STATE))) {
            Integer transCode = DoorStatusEnum.getTransCodeByType(Integer.valueOf(exDataMap.get(PositionEumDef.DOOR_CONTACT_2_STATE)));
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.DOOR_CONTACT_2, transCache.get(buildTransKey(lang, transCode))));
        }
    }



    private void fillSimAndIccidAndImei(List<CustomFieldInfo> customFieldInfoList,String simNO, String iccid, String imei,String carNO) {
        if (Objects.nonNull(simNO)) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.SIM, simNO));
        }
        if (StringUtils.isNotBlank(imei)) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.IMEI, imei));
        }
        if (Objects.nonNull(iccid)) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.ICCID, iccid));
        }
        if (StringUtils.isNotBlank(carNO)) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.CAR_NO, carNO));
        }
    }

    private void fillHeavyDuty(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.HEAVY_DUTY_VALUE))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.LOAD, exDataMap.get(PositionEumDef.HEAVY_DUTY_VALUE) + "t"));
        }
    }

    private void fillAirConditionerStatus(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap, String lang) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.EXT_AC))) {
            Integer transCode = AirConditionStatusEnum.getTransCodeByType(Integer.valueOf(exDataMap.get(PositionEumDef.EXT_AC)));
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.AC_STATUS, transCache.get(buildTransKey(lang, transCode))));
        }
    }

    private void fillDoorStatus(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap, String lang) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.EXT_DOOR))) {
            Integer transCode = DoorStatusEnum.getTransCodeByType(Integer.valueOf(exDataMap.get(PositionEumDef.EXT_DOOR)));
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.DOOR_STATUS, transCache.get(buildTransKey(lang, transCode))));
        }
    }

    private void fillTfCard(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap, String lang) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.MEMORY_STATUS_KEY))) {
            Integer transCode = MemoryStatusEnum.getTransCodeByType(Integer.valueOf(exDataMap.get(PositionEumDef.MEMORY_STATUS_KEY)));
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.TF1, transCache.get(buildTransKey(lang, transCode))));
        }
        if (Objects.nonNull(exDataMap.get(PositionEumDef.MEMORY_STATUS1_KEY))) {
            Integer transCode = MemoryStatusEnum.getTransCodeByType(Integer.valueOf(exDataMap.get(PositionEumDef.MEMORY_STATUS1_KEY)));
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.TF1, transCache.get(buildTransKey(lang, transCode))));
        }
        if (Objects.nonNull(exDataMap.get(PositionEumDef.MEMORY_STATUS2_KEY))) {
            Integer transCode = MemoryStatusEnum.getTransCodeByType(Integer.valueOf(exDataMap.get(PositionEumDef.MEMORY_STATUS2_KEY)));
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.TF2, transCache.get(buildTransKey(lang, transCode))));
        }
    }

    private void fillHumidity(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.EXT_HUMIDITY))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.HUMIDITY, exDataMap.get(PositionEumDef.EXT_HUMIDITY) + "%"));
        }
    }

    private void fillResistance(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.Ext_Resistance))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.RESISTANCE, exDataMap.get(PositionEumDef.Ext_Resistance) + "Ω"));
        }
    }

    private void fillTemperature(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.Ext_Temperature))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.TEMPERATURE, exDataMap.get(PositionEumDef.Ext_Temperature) + "℃"));
        }
        List<String> subTemp = Lists.newArrayList(exDataMap.get(PositionEumDef.Ext_Temperature1), exDataMap.get(PositionEumDef.Ext_Temperature2), exDataMap.get(PositionEumDef.Ext_Temperature3))
                .stream().filter(Objects::nonNull).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(subTemp)) {
            String subTempStr = String.join("℃ ", subTemp).concat("℃");
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.SUB_TEMPERATURE, subTempStr));
        }
    }

    private void fillOil(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.Ext_Oil_Volum))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.MAIN_FUEL_TANK,
                    exDataMap.get(PositionEumDef.Ext_Oil_Volum) + "L(" + exDataMap.get(PositionEumDef.Ext_Oil_Percent) + "%)"));
        }
        if (Objects.nonNull(exDataMap.get(PositionEumDef.Ext_Oil_Volum1))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.AUXILIARY_FUEL_TANK,
                    exDataMap.get(PositionEumDef.Ext_Oil_Volum1) + "L(" + exDataMap.get(PositionEumDef.Ext_Oil_Percent1) + "%)"));
        }
    }

    private void fillVoltage(List<CustomFieldInfo> customFieldInfoList, Map<String, String> exDataMap) {
        if (Objects.nonNull(exDataMap.get(PositionEumDef.Ext_Voltage))) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.VOLTAGE,  Double.parseDouble(exDataMap.get(PositionEumDef.Ext_Voltage)) / 1000 + "V"));
        }
    }

    private void fillAcc(List<CustomFieldInfo> customFieldInfoList, Integer accStatus, Long accTime, String lang) {
        // 0是关，1和2是开
        Integer accStatusTransCode = null;
        if (Objects.equals(0, accStatus)) {
            accStatusTransCode = AccStatusTableTras.OFF.getTransCode();
        } else if (Objects.equals(1, accStatus)) {
            accStatusTransCode = AccStatusTableTras.ON.getTransCode();
        } else if (Objects.equals(2, accStatus)) {
            accStatusTransCode = AccStatusTableTras.ON.getTransCode();
        }
        if (Objects.nonNull(accStatusTransCode)) {
            String accStatusStr = transCache.get(buildTransKey(lang, accStatusTransCode));
            if (Objects.nonNull(accTime)) {
                long nowUnixTimestamp = Instant.now().getEpochSecond();
                long diffSeconds = nowUnixTimestamp - (accTime / 1000);
                String accTimeStr = languageTransService.getDateTimeString(Math.toIntExact(diffSeconds), lang);
                customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.ACC, accStatusStr + "(" + accTimeStr + ")"));
            } else {
                customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.ACC, accStatusStr));
            }
        }
    }

    private void fillPointType (List<CustomFieldInfo> customFieldInfoList, Integer pointType, String lang) {
        if (Objects.nonNull(pointType)) {
            String pointTypeStr = transCache.get(buildTransKey(lang, PointTypeTranslate.getTransCodeByType(pointType)));
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.POINT_TYPE, pointTypeStr));
        }
    }

    private void fillPointTimeAndHeartTime (List<CustomFieldInfo> customFieldInfoList, Long pointTime, Long heartTime, Integer pointType) {

        boolean unknown = PointTypeTranslate.isUnknown(pointType);
        //未定位类型，不填充定位时间
        if (Objects.nonNull(pointTime) && ! unknown) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.POINT_TIME, pointTime));
        }
        if (Objects.nonNull(heartTime)) {
            customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.HEART_TIME, heartTime));
        }
    }

    private void fillMileage(List<CustomFieldInfo> customFieldInfoList) {
        customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.TODAY_MILEAGE));
        customFieldInfoList.add(new CustomFieldInfo(CustomConfigurationFieldDictEnum.TOTAL_MILEAGE));
    }

    private String buildTransKey(String lang, Integer transCode) {
        return lang + "_" + transCode;
    }

}
