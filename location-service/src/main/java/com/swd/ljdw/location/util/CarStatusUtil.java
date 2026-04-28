package com.swd.ljdw.location.util;

import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.location.entity.po.PositionArchive;
import com.swd.ljdw.location.feign.dto.CarStatusDto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 车辆状态解析工具类
 * @author Leon
 * 2019年3月4日 下午7:29:05
 */
public class CarStatusUtil {
	
	public static final String lifeLongFreeTime = "2099-09-09 00:00:00";
	public static final String comparelifeLongFreeTime = "2099-01-01 00:00:00";

//	@Autowired
//	private TreeRestructionService restructionService;

	/**
	 * 获取指定名称扩展字段
	 * @param key
	 * @param carStatusDto
	 * @return
	 */
	public static String getExt(String key, CarStatusDto carStatusDto){
		String exData= carStatusDto.getExData();
		return parseExData(key, exData);
	}
	
	public static String parseExData(String key, String exData) {
		String value = null;
		if(exData!=null&&exData.length()>0){
			Map<String,String> kv=new HashMap<String,String>();
			
			String[] extArray=exData.split(";");
			if(extArray.length>0){
				for(String ext:extArray){
					String[] extKV=ext.split("=");
					if(extKV.length==2){
						kv.put(extKV[0], extKV[1]);
					}
				}
			}
			
			value=kv.get(key);
		}
		
		return value;
	}
	
	/**
	 * 是否包含状态
	 * @param code
	 * @param carStatusDto
	 * @return
	 */
	public static Boolean getStatus(Integer code, CarStatusDto carStatusDto){
		String statusString= carStatusDto.getStatus();
		if(statusString!=null&&statusString.length()>0){
			String[] statusArray=statusString.split(":");
			if(statusArray.length>0){
				Map<Integer,Integer> codeMap=new HashMap<Integer,Integer>();
				for(String status:statusArray){
					if(status.length()>0){
						codeMap.put(Integer.parseInt(status), Integer.parseInt(status));
					}
				}
				
				return codeMap.containsKey(code);
			}
		}
		
		return false;
	}

	/**
	 * 设备是否欠费，可按较小时间处理，也可按平台到期处理，统一进行切换
	 * @param car
	 * @return
	 */
	public static int isExpired(CarDto car) {
		return isExpiredBySmallerTime(car);
	}
	
	private static int isExpiredBySmallerTime(CarDto car) {
		String smallerDate = getExpireTimeBySmallerTime(car);
		/** 平台日期超过7天更新为到期状态 */
		if (DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), smallerDate) > PlatformConstant.EXPIRE_DELAY_DAYS) {//过期
			return 1;
		}else if(DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), smallerDate) > 0 &&
				DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), smallerDate) <= PlatformConstant.EXPIRE_DELAY_DAYS){//缓冲期
			return 2;
		}
		return 0;
	}
	
	private static String getExpireTimeBySmallerTime(CarDto car) {
		if(car.getPlatformTime()==null) {
			throw new RuntimeException("["+car.getCarId()+"]数据异常,plateformTime["+car.getPlatformTime()+"]");
		}
		String serviceTime = car.getPlatformTime();
		if(car.getServiceTime()!=null) {
			serviceTime = car.getServiceTime();
		}
		String smallerDate = serviceTime;
		Long interval = DateTimeUtil.diffDays(car.getPlatformTime(), serviceTime);
		if (interval < 0) {
			smallerDate = car.getPlatformTime();
		}
		return smallerDate;
	}
	
	
	@SuppressWarnings("unused")
	private static Boolean isExpiredByPlatformTime(CarDto car) {
		if(car.getPlatformTime()==null) {
			throw new RuntimeException("["+car.getCarId()+"]数据异常,plateformTime["+car.getPlatformTime()+"]");
		}
		/** 平台日期超过7天更新为到期状态 */
		if (DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), car.getPlatformTime()) > PlatformConstant.EXPIRE_DELAY_DAYS) {
			return true;
		}
		return false;
	}
	/**
	 * dataStr 获取24小时间隔
	 * @author: saiuna
	 * @Date: 2021/1/15  15:03
	 */
	public static Map<String, PositionArchive> getGroupHourByDays(String dataStr, String imei, Long carId) {
		Map<String, PositionArchive> groupHours = new HashMap<>(33);
		for (int i = 0; i < 24; i++) {
			String createTime;
			if (i < 10) {
				createTime = dataStr + " 0" + i + ":00:00";
			} else {
				createTime = dataStr + " " + i + ":00:00";
			}
			PositionArchive positionArchive = new PositionArchive(imei, carId, createTime);
			groupHours.put(createTime, positionArchive);
		}
		return groupHours;
	}

	public static List<List<CarDto>> subListByContion(List<CarDto> data, int count) {
		List<List<CarDto>> result = new ArrayList<>();
		//获取长度
		int size = data.size();
		if (size > 0 && count > 0) {
			List<CarDto> subList = null;
			int semgent = size / count;
			semgent = size % count == 0 ? semgent : semgent + 1;
			for (int i = 0; i < semgent; i++) {
				if (i == semgent - 1) {
					subList = data.subList(count * i, size);
				} else {
					subList = data.subList(count * i, count * (i + 1));
				}
				result.add(subList);
			}
		} else {
			result.add(data);
		}
		return result;
	}

}
