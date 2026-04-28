package com.swd.ljdw.device.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.vo.ExDataVO;
import com.swd.ljdw.api.pojo.location.position.ExDataDTO;
import lombok.NonNull;

import java.util.HashMap;
import java.util.Map;

/**
 * 最后位置扩展数据解析
 *
 * @author Leon 2018年8月17日 上午9:47:48
 */
public class ExDataUtil {

	private static final Map<String, String> exMap = new HashMap<>();

	static {
		exMap.put("v","voltage");
		exMap.put("power","power");
		exMap.put("t","temperature0");
		exMap.put("t1","temperature1");
		exMap.put("t2","temperature2");
		exMap.put("t3","temperature3");
		exMap.put("ob","oilPercent");
		exMap.put("ov","oil");
		exMap.put("ob1","oil1Percent");
		exMap.put("ov1","oil1");
		exMap.put("s","accStatus");
		exMap.put("st","statusTime");
		exMap.put("res","resistance");
		// S711L-对外api字段
		exMap.put("gpsMileage", "gpsMileage");
		exMap.put("obdMeterMileage", "meterMileage");
		exMap.put("obdSpeedMileage", "speedMileage");
		exMap.put("J1939Mileage1", "mileage1");
		exMap.put("J1939Mileage2", "mileage2");
		exMap.put("J1939Mileage3", "mileage3");
		exMap.put("J1939Mileage4", "mileage4");
		exMap.put("J1939Mileage5", "mileage5");
		exMap.put("J1939Mileage6", "mileage6");
		exMap.put("J1939Mileage7", "mileage7");
		exMap.put("J1939Mileage8", "mileage8");
		exMap.put("J1939Mileage9", "mileage9");
		exMap.put("gpsAccumulatedMileage", "gpsAccumulatedMileage");
		exMap.put("obdSpeedAccumulatedMileage", "speedAccumulatedMileage");
		exMap.put("obdMeterAccumulatedMileage", "meterAccumulatedMileage");
		// S711L-业务字段
		exMap.put("vehiclePowerPercent", "vehiclePowerPercent");
		exMap.put("enduranceMileage", "enduranceMileage");
		exMap.put("chargingStatus", "chargingStatus");
		exMap.put("chargingAndDischargingCurrent", "chargingAndDischargingCurrent");
		exMap.put("rotationalSpeed", "rotationalSpeed");
		exMap.put("footBrake", "footBrake");
		exMap.put("handBrake", "handBrake");
		exMap.put("gear", "gear");
		exMap.put("motorTemperature", "motorTemperature");
		exMap.put("vehicleVoltage", "vehicleVoltage");
		exMap.put("DTC_CNT", "faultCodeCount");
		exMap.put("DTC_STAT", "faultCodeStatus");
		exMap.put("CLV", "engineLoadCalculationValue");
		exMap.put("ECT", "coolantTemperature");
		exMap.put("LT", "longTermFuelCorrection");
		exMap.put("MAP", "absolutePressureOfIntakeManifold");
		exMap.put("RPM", "engineSpeed");
		exMap.put("IAA1", "firingTimingAdvanceAngleOfTheFirstCylinder");
		exMap.put("IAT", "intakeTemperature");
		exMap.put("TP", "absoluteThrottlePosition");
		exMap.put("BARO", "atmosphericPressure");
		exMap.put("AT", "ambientTemperature");
		// add by hugc 20230620
		exMap.put("DOOR", "doorStatus");
		exMap.put("AC", "acStatus");
		//手机定位字段
		exMap.put("signalStrength", "signalStrength");
		exMap.put("stepNumber", "stepNumber");
		exMap.put("token", "token");
		//G30L CANBUS参数
		exMap.put("SPEED", "speed");
		exMap.put("FP", "fuelPressure");
		exMap.put("FUR", "fuelUsageRate");
		exMap.put("AF", "airFlow");
		exMap.put("REL", "realtimeEngineLoad");
		exMap.put("VIN", "vin");
	}


	/**
	 * 解析扩展key值
	 *
	 * @param exDataStr the data
	 * @param key       the key
	 * @return string string
	 */
	public static String getKeyValue(String exDataStr,String key){
		if(exDataStr==null){
			return "";
		}
		Map<String, String> dataMap = getExDataMap(exDataStr);

		return dataMap.get(key)==null?"":dataMap.get(key);
	}

	private static String buildExDataStr(@NonNull String key, @NonNull String val){
		return key + "=" + val + ";";
	}
	
	public static Map<String, String> getExDataMap(String exDataStr) {
		Map<String, String> exDataMap = new HashMap<>(16);
		if(!StringUtil.isBlank(exDataStr)){
			String[] dataArray = exDataStr.split(";");
			
			for (String kv : dataArray) {
				String[] kvArray = kv.split("=");
				if (kvArray.length == 2) {
					exDataMap.put(kvArray[0], kvArray[1]);
				}
			}
		}
		return exDataMap;
	}
	
	/**
	 * 新增exData值
	 *
	 * @param key key
	 * @param val 值
	 * @param position position对象
	 */
	public static String addExtData(@NonNull String key, @NonNull String val,Position position) {
		String exData = position.getExData();
		String newVal = buildExDataStr(key, val);
		if (CharSequenceUtil.isBlank(exData)) {
			position.setExData(newVal);
			Map<String, String> map = new HashMap<>();
			map.put(key, val);
			position.setExDataMap(map);
		} else {
			position.setExData(exData + newVal);
			Map<String, String> exDataMap = position.getExDataMap();
			if (CollUtil.isNotEmpty(exDataMap)) {
				exDataMap.put(key, val);
			} else {
				exDataMap = new HashMap<>();
				exDataMap.put(key, val);
				position.setExDataMap(exDataMap);
			}
		}
		return newVal;
	}

	/**
	 * 偏向温度
	 *
	 * @param exData the ex data
	 * @return the ex data dto
	 * @author saiuna
	 */
	public static ExDataDTO autoParseExData(String exData) {
		return autoParseExData(new JSONObject(), exData);
	}

	/**
	 * 解析转换 扩展字段 - （含四温）
	 *
	 * @param exJsonObj 额外添加属性的json对象
	 * @param exDataStr  exdata字符
	 * @return the dto
	 */
	private static ExDataDTO autoParseExData(JSONObject exJsonObj, String exDataStr) {
		//解析扩展字段
		Map<String, Object> exDataMap = autoParseExDataMap(exDataStr);
		if(exDataMap == null){
			return null;
		}

		//转换字段名称
		for (Map.Entry<String, Object> entry : exDataMap.entrySet()) {
			String key = entry.getKey();
			if (exMap.containsKey(key)) {
				exJsonObj.put(exMap.get(key), exDataMap.get(key));
			}
		}

		ExDataDTO exDataDTO = JSON.toJavaObject(exJsonObj, ExDataDTO.class);
		exDataDTO.setTempCount((int)exDataMap.get("tempCount"));
		return exDataDTO;
	}

	/**
	 * 将exData转换成Map，带四温
	 *
	 * @param exDataStr 扩展字段的字符串
	 * @return the map
	 */
	private static Map<String, Object> autoParseExDataMap(String exDataStr){
		Map<String, Object> exDataMap = new HashMap<>();
		if (StringUtil.isBlank(exDataStr)) {
			return null;
		}
		int tempCount = 0;
		String[] exDataArray = exDataStr.split(";");
		for (String exDataPair : exDataArray) {
			if (StringUtil.isNotBlank(exDataPair)) {
				String[] pair = exDataPair.split("=");
				if ("st".equals(pair[0])) {
					exDataMap.put(pair[0], DateTimeUtil.getUTCNowTime(Long.parseLong(pair[1])));
					continue;
				}
				//计算温度数量 1/2/4
				if (pair[0].startsWith("t")) {
					tempCount++;
				}
				if (pair.length >= 2){
					exDataMap.put(pair[0], pair[1]);
				}
			}
		}
		exDataMap.put("tempCount", tempCount);
		return exDataMap;
	}

	/**
	 * 自动解析exData
	 *
	 * @param exData the ex data
	 * @return the ex data vo
	 */
	public static ExDataVO autoParseExDataVO(String exData){
		Map<String, Object> dataMap = autoParseExDataMap(exData);
		if(dataMap == null){
			return null;
		}
		return JSON.toJavaObject(new JSONObject(dataMap), ExDataVO.class);
	}

	/**
	 * 解析转换 --- 模板menthod
	 *
	 * @param <T>      the type parameter
	 * @param position the position
	 * @param clazz    the clazz
	 * @param backNull 为空是是否返回 Null, false ： 返回clazz的新实例
	 * @return the t
	 */
	public static  <T> T autoParseToBean(Position position, Class<T> clazz, boolean backNull) {
		return autoParseToBean(new JSONObject(), position,clazz, backNull);
	}

	/**
	 * 解析转换 --- 模板menthod
	 *
	 * @param <T>        the type parameter
	 * @param jsonObject the json object
	 * @param position   the position
	 * @param clazz      the clazz
	 * @param backNull   为空是是否返回 Null, false ： 返回clazz的新实例
	 * @return the t
	 */
	public static  <T> T autoParseToBean(JSONObject jsonObject, Position position,  Class<T> clazz, boolean backNull) {
		Map<String, Object> exDataMap = new HashMap<>();
		String exData = position.getExData();
		if (StringUtil.isBlank(exData)) {
			if (backNull) {
				return null;
			}
			try {
				return clazz.newInstance();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		String[] exDataArray = exData.split(";");
		for (String exDataPair : exDataArray) {
			if (StringUtil.isNotBlank(exDataPair)) {
				String[] pair = exDataPair.split("=");
				if ("st".equals(pair[0])) {
					exDataMap.put(pair[0], DateTimeUtil.getUTCNowTime(Long.parseLong(pair[1])));
					continue;
				}
				exDataMap.put(pair[0], pair[1]);
			}
		}
		//转换字段名称
		for (Map.Entry<String, Object> entry : exDataMap.entrySet()) {
			String key = entry.getKey();
			if (exMap.containsKey(key)) {
				jsonObject.put(exMap.get(key), exDataMap.get(key));
			}
		}
		return JSON.toJavaObject(jsonObject, clazz);
	}

}
