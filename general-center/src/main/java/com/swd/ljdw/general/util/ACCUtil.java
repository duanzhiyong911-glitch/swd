package com.swd.ljdw.general.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 方向判断工具类
 * @author Leon
 * 2019年1月31日 上午9:40:24
 */
public class ACCUtil {
	/**
	 * 获取ACC状态
	 * @param status
	 * @return
	 */
	public static Boolean getAccStatus(String status){
		if(status==null||"".equals(status)){
			return false;
		}
		
		String[] statusArray=status.split(":");
		if(statusArray.length>0){
			List<String> statuses=Arrays.asList(statusArray);
			if(statuses.contains("5")){
				return true;
			}
		}
		
		return false;
	}

	/**
	 * 是否含 ACC
	 * @param exData
	 * @return  exData.contains("s=")
	 */
	public static Boolean isHaveAcc(String exData) {
		if (StringUtil.isBlank(exData)) {
			return Boolean.FALSE;
		}
		String[] split = exData.split(";");
		for (String s : split) {
			if ("s=0".equals(s) || "s=1".equals(s)) {
				return Boolean.TRUE;
			}
		}
		return Boolean.FALSE;
	}
	
	public static Boolean getOverSpeed(String alarm) {
		if (StringUtil.isBlank(alarm)) {
			return false;
		}
		String[] alarmArray = alarm.split(":");
		if (alarmArray.length >0) {
			List<String> alarmList = Arrays.asList(alarmArray);
            for (int i = 0; i < alarmList.size(); i++) {
				if (alarmList.get(i).startsWith("5,")) {
					return true;
				}
			}   
		}	
		return false;
	}

	/**
	 * 获取数值的二分值，以及首位的下标值, size必须大于0
	 * @param size 数组大小
	 * @author saiuna
	 * @Date: 2021/4/22  14:09
	 */
	public static Set<Integer> getAccRandomIndex(int size) {
		Set<Integer> randomSet = new HashSet<>();
		if (size <= 0) {
			return randomSet;
		}
		if (size == 1) {
			randomSet.add(0);
			return randomSet;
		}

		randomSet.add(0);
		randomSet.add(size - 1);
		int middle = size / 2;
		randomSet.add(middle);
		if (size < 4) {
			return randomSet;
		}
		randomSet.add(size / 4);
		randomSet.add((size + middle) / 2);
		return randomSet;
	}

	/**
	 * 简单判断ACC状态
	 *
	 * @return true if status contains char of "s=1"
	 * @author saiuna
	 * @Date: 2021/3/17  15:29
	 */
	public static Boolean getSimpleAcc(String exData) {
		if (StringUtil.isBlank(exData)) {
			return Boolean.FALSE;
		}
		String[] split = exData.split(";");
		for (String s : split) {
			if ("s=1".equals(s)) {
				return Boolean.TRUE;
			}
		}
		return Boolean.FALSE;
	}

	public static void main(String[] args) {

//		Double totalRefuel = 119D;
//		double mileage = 288.65;
//		BigDecimal bdtFuelAvg = new BigDecimal(totalRefuel * 100 / mileage);
//		System.out.println(bdtFuelAvg.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
//		System.out.println((10  + (10/2)) /2);
//		System.out.println(getSimpleAcc("res=1960;resex=1928;s=0;t=26;t1=27;t2=28;t3=27;v=13520"));

		String sad = "s=1";
		System.out.println(getSimpleAcc(sad));

//		String[] split = sad.split(";");
//		for (String s : split) {
//			if (s.equals("s=1")) {
//
//			}
//		}
//
//		System.out.println(sad.contains("s=1"));
	}



}
