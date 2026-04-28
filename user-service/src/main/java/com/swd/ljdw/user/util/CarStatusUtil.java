package com.swd.ljdw.user.util;

import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.service.tree.TreeRestructionService;
import com.swd.ljdw.user.constant.PlatformConstant;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

/**
 * 车辆状态解析工具类
 * @author Leon
 * 2019年3月4日 下午7:29:05
 */
public class CarStatusUtil {
	
	public static final String lifeLongFreeTime = "2099-09-09 00:00:00";
	public static final String comparelifeLongFreeTime = "2099-01-01 00:00:00";

	@Autowired
	private TreeRestructionService restructionService;

//	/**
//	 * 获取指定名称扩展字段
//	 * @param key
//	 * @param carStatus
//	 * @return
//	 */
//	public static String getExt(String key,CarStatus carStatus){
//		String exData=carStatus.getExData();
//		return parseExData(key, exData);
//	}
//
//	public static String parseExData(String key, String exData) {
//		String value = null;
//		if(exData!=null&&exData.length()>0){
//			Map<String,String> kv=new HashMap<String,String>();
//
//			String[] extArray=exData.split(";");
//			if(extArray.length>0){
//				for(String ext:extArray){
//					String[] extKV=ext.split("=");
//					if(extKV.length==2){
//						kv.put(extKV[0], extKV[1]);
//					}
//				}
//			}
//
//			value=kv.get(key);
//		}
//
//		return value;
//	}
//
//	/**
//	 * 是否包含状态
//	 * @param code
//	 * @param carStatus
//	 * @return
//	 */
//	public static Boolean getStatus(Integer code,CarStatus carStatus){
//		String statusString=carStatus.getStatus();
//		if(statusString!=null&&statusString.length()>0){
//			String[] statusArray=statusString.split(":");
//			if(statusArray.length>0){
//				Map<Integer,Integer> codeMap=new HashMap<Integer,Integer>();
//				for(String status:statusArray){
//					if(status.length()>0){
//						codeMap.put(Integer.parseInt(status), Integer.parseInt(status));
//					}
//				}
//
//				return codeMap.containsKey(code);
//			}
//		}
//
//		return false;
//	}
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
	 * 设备是否欠费，可按较小时间处理，也可按平台到期处理，统一进行切换
	 * @param carDto
	 * @return
	 */
	public static int isExpired(CarDto carDto) {
		return isExpiredBySmallerTime(carDto);
	}
	
	private static int isExpiredBySmallerTime(CarDto carDto) {
		String smallerDate = getExpireTimeBySmallerTime(carDto);
		/** 平台日期超过7天更新为到期状态 */
		if (DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), smallerDate) > PlatformConstant.EXPIRE_DELAY_DAYS) {//过期
			return 1;
		}else if(DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), smallerDate) > 0 &&
				DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), smallerDate) <= PlatformConstant.EXPIRE_DELAY_DAYS){//缓冲期
			return 2;
		}
		return 0;
	}
	
	private static String getExpireTimeBySmallerTime(CarDto carDto) {
		if(carDto.getPlatformTime()==null) {
			throw new RuntimeException("["+ carDto.getCarId()+"]数据异常,plateformTime["+ carDto.getPlatformTime()+"]");
		}
		String serviceTime = carDto.getPlatformTime();
		if(carDto.getServiceTime()!=null) {
			serviceTime = carDto.getServiceTime();
		}
		String smallerDate = serviceTime;
		Long interval = DateTimeUtil.diffDays(carDto.getPlatformTime(), serviceTime);
		if (interval < 0) {
			smallerDate = carDto.getPlatformTime();
		}
		return smallerDate;
	}
	
	
	@SuppressWarnings("unused")
	private static Boolean isExpiredByPlatformTime(CarDto carDto) {
		if(carDto.getPlatformTime()==null) {
			throw new RuntimeException("["+ carDto.getCarId()+"]数据异常,plateformTime["+ carDto.getPlatformTime()+"]");
		}
		/** 平台日期超过7天更新为到期状态 */
		if (DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), carDto.getPlatformTime()) > PlatformConstant.EXPIRE_DELAY_DAYS) {
			return true;
		}
		return false;
	}
	
	public static void setServiceState(CarDto carDto) {
		carDto.setServiceState(isExpired(carDto));
	}
	
	public static String getExpireTime(CarDto carDto) {
		return getExpireTimeBySmallerTime(carDto);
	}
	
	public void sendServiceStateToTree(CarDto carDto) {
		/**通知树形组件更新数据*/
//		ApplicationContext context = ContextLoader.getCurrentWebApplicationContext();
//		TreeRestructionServiceImpl treeServiceNew = context.getBean(TreeRestructionServiceImpl.class);
		if (isExpired(carDto)==1) {
			restructionService.setNodeAttr(carDto.getCarId(), 1, 1);//过期
		}else if(isExpired(carDto)==0){
			restructionService.setNodeAttr(carDto.getCarId(), 1, 0);//正常
		}
	}

	public static void main(String[] args) {
//		System.out.println(getStatus(9,null));
	}

}
