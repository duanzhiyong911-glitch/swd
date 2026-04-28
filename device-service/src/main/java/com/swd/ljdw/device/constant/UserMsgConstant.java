package com.swd.ljdw.device.constant;

import com.swd.ljdw.device.util.StringUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 消息中心APP推送数据国际化
 *
 * @author Leon
 * 2018年8月8日 下午5:14:32
 */
public class UserMsgConstant {
	private static Map<String, String> cnMap = new HashMap<>();
	private static Map<String, String> hkMap = new HashMap<>();
	private static Map<String, String> enMap = new HashMap<>();
	private static Map<String, String> arMap = new HashMap<>();
	private static Map<String, String> frMap = new HashMap<>();
	private static Map<String, String> viMap = new HashMap<>();

	private static final String  Maintenance_Content="mt_content_";
	private static final String  Maintenance_Title="mt_title";


	static {
		cnMap.put("录音指令", "录音指令");
		cnMap.put("录音信息", "录音信息");
		cnMap.put("设置指令", "设置指令");
		cnMap.put("控制指令", "控制指令");
		cnMap.put("查询指令", "查询指令");

//		cnMap.put("mt_content_1", "里程已达到100km");
//		cnMap.put("mt_content_2", "达到指定里程");
//		cnMap.put("mt_content_3", "保养日期已到设定前三天，在不保养就来不及了");
//		cnMap.put("mt_content_4", "到达指定保养日期");

		hkMap.put("录音指令", "錄音指令");
		hkMap.put("录音信息", "錄音信息");
		hkMap.put("设置指令", "設置指令");
		hkMap.put("控制指令", "控制指令");
		hkMap.put("查询指令", "查詢指令");

		enMap.put("录音指令", "Recording command");
		enMap.put("录音信息", "Recording information");
		enMap.put("设置指令", "Setting command");
		enMap.put("控制指令", "Control command");
		enMap.put("查询指令", "Query command");

		arMap.put("录音指令", "تسجيل الأوامر");
		arMap.put("录音信息", "تسجيل المعلومات");
		arMap.put("设置指令", "وضع القيادة");
		arMap.put("控制指令", "قيادة السيطرة");
		arMap.put("查询指令", "قيادة الاستعلام");

		frMap.put("录音指令", "Commande d'enregistrement");
		frMap.put("录音信息", "Enregistrement d'informations");
		frMap.put("设置指令", "Commande de réglage");
		frMap.put("控制指令", "Commande de contrôle");
		frMap.put("查询指令", "Commande de requête");

		viMap.put("录音指令", "Ghi thông tin");
		viMap.put("录音信息", "Lệnh ghi âm");
		viMap.put("设置指令", "Cài đặt lệnh");
		viMap.put("控制指令", "Lệnh điều khiển");
		viMap.put("查询指令", "Lệnh truy vấn");

		cnMap.put("mt_title", "保养提醒");
		cnMap.put("mt_content_1", "尊敬的[device]车主，您的车辆当前里程为[mileages]Km，请及时保养！");
		cnMap.put("mt_content_2", "尊敬的[device]车主，您的车辆里程已达到[mileages]Km，请及时保养！");
		cnMap.put("mt_content_3", "尊敬的[device]车主，截止[nextTime]还有三天，当前里程为[mileages]Km，请及时保养！");
		cnMap.put("mt_content_4", "尊敬的[device]车主，当前日期为[nextTime]，当前里程为[mileages]Km，请及时保养！");

		hkMap.put("mt_title", "保養提醒");
		hkMap.put("mt_content_1", "尊敬的[device]車主，您的車輛當前裏程為[mileages]Km，請及時保養！");
		hkMap.put("mt_content_2", "尊敬的[device]車主，您的車輛裏程已達到[mileages]Km，請及時保養！");
		hkMap.put("mt_content_3", "尊敬的[device]車主，截止[nextTime]還有三天，當前裏程為[mileages]Km，請及時保養！");
		hkMap.put("mt_content_4", "尊敬的[device]車主，當前日期為[nextTime]，當前裏程為[mileages]Km，請及時保養！");

		enMap.put("mt_title", "Maintenance reminder");
		enMap.put("mt_content_1", "Dear [device] owner, the current mileage of your vehicle is [mileages]Km, please maintain it in time！");
		enMap.put("mt_content_2", "Dear [device] owner, your vehicle mileage has reached [mileages]Km, please maintain it in time！");
		enMap.put("mt_content_3", "Dear [device] owner, there are still three days until [nextTime], the current mileage is [mileages]Km, please maintain it in time！");
		enMap.put("mt_content_4", "Dear [device] owner, the current date is [nextTime] and the current mileage is [mileages]Km, please maintain it in time！");
	}

	/**
	 * 获取推送语言
	 *
	 * @param key
	 * @param lang
	 * @return
	 */
	public static String getPushString(String key, String lang) {
		String result = enMap.get(key);

		if (StringUtil.isBlank(lang)) {
			return result;
		}

		String langStr = lang.toUpperCase();

		if (langStr.contains("CN")) {
			result = cnMap.get(key);
		} else if (langStr.contains("HK")) {
			result = hkMap.get(key);
		} else if (langStr.contains("EN")) {
			result = enMap.get(key);
		} else if (langStr.contains("AR")) {
			result = arMap.get(key);
		} else if (langStr.contains("FR")) {
			result = frMap.get(key);
		} else if (langStr.contains("VI")) {
			result = viMap.get(key);
		}

		return result;
	}

	public static String getCarMaintenaceMsg(Integer key, String lang) {
		return getPushString(Maintenance_Content + key, lang);
	}

	public static String getMaintenaceTitle(Integer remindKind, String lang) {
//		if (remindKind == CarBussinessConstant.MileageMaintenanceEnum.PRE_100_KM.getCode() ||
//				remindKind == CarBussinessConstant.MileageMaintenanceEnum.ARRIVAL_MILEAGE.getCode()) {
//			remindKind = 1;
//		} else {
//			remindKind = 2;
//		}
//		String pushString = getPushString(Maintenance_Title + remindKind, lang);
//		return StringUtil.isBlank(pushString) ? getPushString(Maintenance_Title + remindKind, lang) : pushString;
		return  getPushString(Maintenance_Title, lang);
	}
}
