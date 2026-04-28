package com.swd.ljdw.general.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.entity.pojo.*;
import lombok.NonNull;
import org.springframework.beans.BeanUtils;

import java.util.Collections;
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

		String[] dataArray=exDataStr.split(";");

		Map<String,String> dataMap=new HashMap<>(16);
		for(String kv:dataArray){
			String[] kvArray=kv.split("=");
			if(kvArray.length==2){
				dataMap.put(kvArray[0], kvArray[1]);
			}
		}

		return dataMap.get(key)==null?"":dataMap.get(key);
	}

	private static String buildExDataStr(@NonNull String key, @NonNull String val){
		return key + "=" + val + ";";
	}

	/**
	 * 新增exData值
	 *
	 * @param key key
	 * @param val 值
	 * @param position position对象
	 */
	public static String addExtData(@NonNull String key, @NonNull String val,Position position){
		String exData = position.getExData();
		String newVal = buildExDataStr(key, val);
		if(CharSequenceUtil.isBlank(exData)){
			position.setExData(newVal);
			Map<String, String> map= new HashMap<>();
			map.put(key,val);
			position.setExDataMap(map);
		}else {
			position.setExData(exData+newVal);
			Map<String, String> exDataMap = position.getExDataMap();
			if(CollUtil.isNotEmpty(exDataMap)){
				exDataMap.put(key,val);
			}else {
				exDataMap = new HashMap<>();
				exDataMap.put(key,val);
				position.setExDataMap(exDataMap);
			}
		}
		return newVal;
	}

	/**
	 * Auto parse ex data ex data dto.
	 *
	 * @param position the position
	 * @return the ex data dto
	 * @deprecated 请使用 ExDataDTO autoParseExData(JSONObject exJsonObj, String exDataStr) 方法
	 */
	@Deprecated
	public static ExDataDTO autoParseExData(Position position) {
		return autoParseExData(new JSONObject(), position);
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
				exDataMap.put(pair[0], pair[1]);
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
	 * 自动解析exData（废弃）
	 *
	 * @param exDataJO the ex data jo
	 * @param position the position
	 * @return the ex data dto
	 * @deprecated 待转移后废弃  解析转换 扩展字段。请使用 autoParseExData(exDataJO, position.getExData())
	 */
	@Deprecated
	private static ExDataDTO autoParseExData(JSONObject exDataJO, Position position) {
		if (position == null) {
			return null;
		}
		return autoParseExData(exDataJO, position.getExData());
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
	public static  <T> T autoParseToBean(Position position,  Class<T> clazz, boolean backNull) {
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

	/**
	 * 解析exData对象加入到Position中
	 *
	 * @param position the position
	 * @return the position with ex data obj dto
	 */
	public static PositionWithExDataObjDTO parsePositionExData(Position position){
		ExDataDTO exDataDTO = autoParseExData(position.getExData());
		PositionWithExDataObjDTO dto = new PositionWithExDataObjDTO();
		dto.setExDataObj(exDataDTO);
		return dto;
	}

	/**
	 * not what i want
	 *
	 * @param position the position
	 * @return the position temp vo
	 * @deprecated 请使用 PositionWithExDataObjDTO parsePositionExData(Position position) 方法
	 */
	@Deprecated
	public static PositionTempVO autoParseExDataPosition(Position position) {
		//解析扩展字段
		Map<String, Object> exDataMap = new HashMap<>();
		String exData = position.getExData();
		if (StringUtil.isBlank(exData)) {
			return null;
		}
		int tempCount = 0;
		String[] exDataArray = exData.split(";");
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
				exDataMap.put(pair[0], pair[1]);
			}
		}

		//转换字段名称
		JSONObject exDataJO = new JSONObject();
		for (Map.Entry<String, Object> entry : exDataMap.entrySet()) {
			String key = entry.getKey();
			if (exMap.containsKey(key)) {
				exDataJO.put(exMap.get(key), exDataMap.get(key));
			}
		}
		PositionTempVO positionTempVO = new PositionTempVO();

		BeanUtils.copyProperties(position, positionTempVO);
		PositionTempVO source = JSONObject.toJavaObject(exDataJO, PositionTempVO.class);
		positionTempVO.setTempCount(tempCount);
		BeanUtils.copyProperties(source, positionTempVO, BeanUtil.getNullPropertyNames(source));
		return positionTempVO;
	}


	/**
	 * Ex data parse position view.
	 *
	 * @param position the position
	 * @return the position view
	 * @deprecated 请使用 PositionWithExDataObjDTO parsePositionExData(Position position) 方法
	 */
	@Deprecated
	public static PositionView exDataParse(Position position) {
		String[][] mappers = {{"v","voltage"},
				{"power","power"},
				{"t","temperature"},
				{"ob","oilPercent"},
				{"ov","oil"},
				{"ob1","oil1Percent"},
				{"ov1","oil1"},
				{"s","accStatus"},
				{"st","statusTime"},
				{"res","resistance"}};
		PositionView positionView = new PositionView();

		//解析扩展字段
		Map<String,Object> exDataMap = new HashMap<>();
		String exData = position.getExData();
		if(StringUtil.isBlank(exData)) {
			return null;
		}
		String[] exDataArray = exData.split(";");
		for(String exDataPair:exDataArray) {
			if (StringUtil.isNotBlank(exDataPair)) {
				String[] pair = exDataPair.split("=");
				if("st".equals(pair[0])) {
					exDataMap.put(pair[0], DateTimeUtil.getUTCNowTime(Long.parseLong(pair[1])));
				}else {
					exDataMap.put(pair[0], pair[1]);
				}
			}
		}

		//转换字段名称
		JSONObject exDataJO = new JSONObject();
		for(String[] mapper:mappers) {
			if(exDataMap.get(mapper[0])!=null) {
				exDataJO.put(mapper[1], exDataMap.get(mapper[0]));
			}
		}

		BeanUtils.copyProperties(position, positionView);
		PositionView source = JSONObject.toJavaObject(exDataJO, PositionView.class);
		BeanUtils.copyProperties(source, positionView, BeanUtil.getNullPropertyNames(source));
		return positionView;
	}
	/**
	 * 解析扩展key值
	 *
	 * @param exDataStr the data
	 * @return Map
	 */
	public static Map<String,String> parseMap(String exDataStr){
		if(exDataStr == null){
			return Collections.emptyMap();
		}
		String[] dataArray=exDataStr.split(";");
		Map<String,String> dataMap=new HashMap<>(16);
		for(String kv:dataArray){
			String[] kvArray=kv.split("=");
			if(kvArray.length==2){
				dataMap.put(kvArray[0], kvArray[1]);
			}
		}
		return dataMap;
	}

	/**
	 * Main.
	 *
	 * @param args the args
	 */
	public static void main(String[] args){
		System.out.println(getKeyValue("power=42;a=1;b=2","b"));
	}

}
