package com.swd.ljdw.function.pack.constant;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.commons.constant.LangConstant;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStreamReader;
import java.util.*;

/**
 * 前端标签翻译 That's enough
 * @author: saiuna
 * @Date: 2020/11/9  16:18
 */
@Slf4j
public class TagTranslate {

	//cn简体中文,hk繁体中文,ar阿拉伯语,de德语,es西班牙语,fa波斯语,fr法语,id印尼语,it意大利语,pt葡萄牙语,ru俄语,vi越南语
	public static String[] lanCodes = {
			LangConstant.Chinese,LangConstant.HongKong,LangConstant.English,LangConstant.Arabic,
			LangConstant.German,LangConstant.Spanish,LangConstant.Farsi,LangConstant.French,
			LangConstant.Indonesian,LangConstant.Italian,LangConstant.Portuguese,LangConstant.Russian,LangConstant.Vietnamese };
	
	private static Map<String,Properties> langMap = new HashMap<>();

	/**
	 * 开放-获取语言code集合
	 * @author: saiuna
	 * @Date: 2020/12/21  11:11
	 */
	public static String[] getLangCodes() {
		return lanCodes;
	}

	static {
		try {
			for (String lanCode : lanCodes) {
				Properties properties = new Properties();
				InputStreamReader reader = new InputStreamReader(TagTranslate.class.getClassLoader().getResourceAsStream("tag_" + lanCode + ".properties"),
						"UTF-8");
				properties.load(reader);
				langMap.put(lanCode, properties);
				reader.close();
				log.info("正在加载 {} 的tag语言文件", lanCode);
			}
		} catch (Exception e) {
			log.error("加载标签文件失败==============================================================", e);
		}
	}
	
	/**
	 * 翻译前端标签, 默认为中文
	 * @author: saiuna
	 * @Date: 2020/11/9  16:28
	 */
	public static String getTagTrans(String tagKey, String lang){
		if (CharSequenceUtil.isBlank(tagKey)) {
			return tagKey;
		}
		lang = CharSequenceUtil.isBlank(lang) ? LangConstant.Chinese : lang;
		String lanCode = LangConstant.getLanCode(lang);
		try {
			Properties properties = langMap.get(lanCode);
			return properties == null ? tagKey :  properties.getProperty(tagKey, tagKey);
		} catch (Exception e) {
			log.error("Tag获取翻译失败---", e);
		}
		return tagKey;
	}

	/**
	 * 翻译
	 * @param checkIsEn
	 * @author saiuna
	 * @Date: 2021/4/8  14:18
	 */
	public static String getTagTrans(String tagKey, String lang, boolean checkIsEn){
		boolean contains = lang.toLowerCase().contains("en");
		return contains ? tagKey : getTagTrans(tagKey, lang);
	}

	/**
	 * 翻译前端标签, 批量翻译
	 * @author: saiuna
	 * @Date: 2020/11/9  16:44
	 */
	public static List<String> getTagTrans(String [] tagKeys, String lang){
		if (tagKeys == null || tagKeys.length == 0) {
			return Collections.EMPTY_LIST;
		}

		if (CharSequenceUtil.isBlank(lang)) {
			lang = LangConstant.Chinese;
		}

		String lanCode = LangConstant.getLanCode(lang);
		List<String> keys = new ArrayList<>(tagKeys.length + 1);
		Properties properties = langMap.get(lanCode);

		for (String key : tagKeys) {
			String tempKey = properties.getProperty(key);
			tempKey = tempKey == null ? key : tempKey;
			keys.add(tempKey);
		}
		return keys;
	}

	/**
	 * 翻译前端标签, 批量翻译
	 * @author: saiuna
	 * @Date: 2020/11/9  16:44
	 */
	public static List<String> getTagTrans(List<String> tagKeys, String lang){
		if (tagKeys == null || tagKeys.size() == 0) {
			return Collections.EMPTY_LIST;
		}

		if (CharSequenceUtil.isBlank(lang)) {
			lang = LangConstant.Chinese;
		}

		String lanCode = LangConstant.getLanCode(lang);
		List<String> keys = new ArrayList<>(tagKeys.size());
		Properties properties = langMap.get(lanCode);

		for (String key : tagKeys) {
			String tempKey = properties.getProperty(key);
			tempKey = tempKey == null ? key : tempKey;
			keys.add(tempKey);
		}
		return keys;
	}

	public static void main(String[] args) {
//		String lang = "ar";
//		System.out.println(TagTranslate.getTagTrans("Offline", lang));
//		System.out.println(TagTranslate.getTagTrans("UnUse", lang));

	}

}
