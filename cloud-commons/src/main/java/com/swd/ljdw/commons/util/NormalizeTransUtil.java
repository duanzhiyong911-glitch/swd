package com.swd.ljdw.commons.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.StrPool;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * The type Trans util.
 *
 * @author icxx
 * @version 1.0
 * @since 2023 -05-11 19:14:39
 */
@Slf4j
public class NormalizeTransUtil {
    /**
     * 简体中文
     */
    private static final List<String> TRANSLATE_NORMALIZE_CN= Lists.newArrayList("cn","zh_cn","zh_CN","zh-CN","zh-cn","CN","ZH_CN");
    /**
     * 繁体
     */
    private static final List<String> TRANSLATE_NORMALIZE_HK=Lists.newArrayList("hk","zh_hk","zh_HK","tw","zh_TW","TW","HK");
    /**
     * 阿拉伯语
     */
    private static final List<String> TRANSLATE_NORMALIZE_AR=Lists.newArrayList("ar","AR");
    /**
     * 德语
     */
    private static final List<String> TRANSLATE_NORMALIZE_DE=Lists.newArrayList("de","DE");
    /**
     * 西班牙语
     */
    private static final List<String> TRANSLATE_NORMALIZE_ES=Lists.newArrayList("es","ES");
    /**
     * 波斯语
     */
    private static final List<String> TRANSLATE_NORMALIZE_FA=Lists.newArrayList("fa","FA");
    /**
     * 法语
     */
    private static final List<String> TRANSLATE_NORMALIZE_FR=Lists.newArrayList("fr","FR");
    /**
     * 印尼语
     */
    private static final List<String> TRANSLATE_NORMALIZE_YN=Lists.newArrayList("yn","id");
    /**
     * 意大利语
     */
    private static final List<String> TRANSLATE_NORMALIZE_IT=Lists.newArrayList("it","IT");
    /**
     * 葡萄牙语
     */
    private static final List<String> TRANSLATE_NORMALIZE_PT=Lists.newArrayList("pt","pt-BR");
    /**
     * 俄语
     */
    private static final List<String> TRANSLATE_NORMALIZE_RU=Lists.newArrayList("ru","RU");
    /**
     * 越南语
     */
    private static final List<String> TRANSLATE_NORMALIZE_VI=Lists.newArrayList("vi","VI");
    /**
     * 英语
     */
    private static final List<String> TRANSLATE_NORMALIZE_EN=Lists.newArrayList("en","EN");
    /**
     * 孟加拉语
     */
    private static final List<String> TRANSLATE_NORMALIZE_BN=Lists.newArrayList("bn","bg");
    /**
     * 希伯来语
     */
    private static final List<String> TRANSLATE_NORMALIZE_HE=Lists.newArrayList("he","HE");
    /**
     * 荷兰语
     */
    private static final List<String> TRANSLATE_NORMALIZE_NL=Lists.newArrayList("nl","NL");
    /**
     * 土耳其语
     */
    private static final List<String> TRANSLATE_NORMALIZE_TR=Lists.newArrayList("tr","tr-TR");

    /**
     * 印地语
     */
    private static final List<String> TRANSLATE_NORMALIZE_HINDI=Lists.newArrayList("hindi","HINDI");

    /**
     * 格鲁吉亚语
     */
    private static final List<String> TRANSLATE_NORMALIZE_GEO=Lists.newArrayList("geo","GEO","ka");


    /**波兰语*/
    private static final List<String> TRANSLATE_NORMALIZE_PL=Lists.newArrayList("pl","PL");

    /**
     * 蒙古语
     */
    private static final List<String> TRANSLATE_NORMALIZE_MN=Lists.newArrayList("mn","MN");
    /**
     * 罗马尼亚语
     */
    private static final List<String> TRANSLATE_NORMALIZE_RO=Lists.newArrayList("ro","RO");
    /**
     * 阿尔巴尼亚语
     */
    private static final List<String> TRANSLATE_NORMALIZE_SQ=Lists.newArrayList("sq","SQ");
    /**
     * 老挝语
     */
    private static final List<String> TRANSLATE_NORMALIZE_LO=Lists.newArrayList("lo","LO");

    /**
     * 阿姆哈拉语
     */
    private static final List<String> TRANSLATE_NORMALIZE_AM=Lists.newArrayList("am","am");
    /**
     * 日语
     */
    private static final List<String> TRANSLATE_NORMALIZE_JA=Lists.newArrayList("ja","JA");
    /**
     * 韩语
     */
    private static final List<String> TRANSLATE_NORMALIZE_KO=Lists.newArrayList("ko","KO");
    /**
     * 缅甸语
     */
    private static final List<String> TRANSLATE_NORMALIZE_MY=Lists.newArrayList("my","MY");
    /**
     * 挪威语
     */
    private static final List<String> TRANSLATE_NORMALIZE_NO=Lists.newArrayList("no","NO");
    /**
     * 泰语
     */
    private static final List<String> TRANSLATE_NORMALIZE_TH=Lists.newArrayList("th","TH");


    /**
     * 规范化编码，跟数据库对应
     *
     * @param lang 语言编码
     * @return 数据库编码 string
     */
    public static String normalizeLang(String lang){
        if(TRANSLATE_NORMALIZE_CN.contains(lang)){
            return "cn";
        }
        if(TRANSLATE_NORMALIZE_HK.contains(lang)){
            return "hk";
        }
        if(TRANSLATE_NORMALIZE_AR.contains(lang)){
            return "ar";
        }
        if(TRANSLATE_NORMALIZE_DE.contains(lang)){
            return "de";
        }
        if(TRANSLATE_NORMALIZE_ES.contains(lang)){
            return "es";
        }
        if(TRANSLATE_NORMALIZE_FA.contains(lang)){
            return "fa";
        }
        if(TRANSLATE_NORMALIZE_FR.contains(lang)){
            return "fr";
        }
        if(TRANSLATE_NORMALIZE_YN.contains(lang)){
            return "yn";
        }
        if(TRANSLATE_NORMALIZE_IT.contains(lang)){
            return "it";
        }
        if(TRANSLATE_NORMALIZE_PT.contains(lang)){
            return "pt";
        }
        if(TRANSLATE_NORMALIZE_RU.contains(lang)){
            return "ru";
        }
        if(TRANSLATE_NORMALIZE_VI.contains(lang)){
            return "vi";
        }
        if(TRANSLATE_NORMALIZE_EN.contains(lang)){
            return "en";
        }
        if(TRANSLATE_NORMALIZE_BN.contains(lang)){
            return "bn";
        }
        if(TRANSLATE_NORMALIZE_HE.contains(lang)){
            return "he";
        }
        if(TRANSLATE_NORMALIZE_NL.contains(lang)){
            return "nl";
        }
        if(TRANSLATE_NORMALIZE_TR.contains(lang)){
            return "tr";
        }
        if(TRANSLATE_NORMALIZE_HINDI.contains(lang)){
            return "hindi";
        }
        if(TRANSLATE_NORMALIZE_GEO.contains(lang)){
            return "geo";
        }
        if(TRANSLATE_NORMALIZE_PL.contains(lang)){
            return "pl";
        }
        if(TRANSLATE_NORMALIZE_MN.contains(lang)){
            return "mn";
        }
        if(TRANSLATE_NORMALIZE_RO.contains(lang)){
            return "ro";
        }
        if(TRANSLATE_NORMALIZE_SQ.contains(lang)){
            return "sq";
        }
        if(TRANSLATE_NORMALIZE_LO.contains(lang)){
            return "lo";
        }
        if(TRANSLATE_NORMALIZE_AM.contains(lang)){
            return "am";
        }
        if(TRANSLATE_NORMALIZE_JA.contains(lang)){
            return "ja";
        }
        if(TRANSLATE_NORMALIZE_KO.contains(lang)){
            return "ko";
        }
        if(TRANSLATE_NORMALIZE_MY.contains(lang)){
            return "my";
        }
        if(TRANSLATE_NORMALIZE_NO.contains(lang)){
            return "no";
        }
        if (TRANSLATE_NORMALIZE_TH.contains(lang)){
            return "th";
        }
        return "";
    }

    /**
     * 根据缓存的对象，获取指定的字段值（lang已经规范化）
     *
     * @param objStr 字符串对象
     * @param lang   语言编码
     * @return 数据库编码对应的值 string
     */
    public static String strObjToFieldWhitNormalize(String objStr,String lang){
        lang = normalizeLang(lang);
        return strObjToField(objStr,lang);
    }

    /**
     * 根据缓存的对象，获取指定的字段值（lang无规范化）
     *
     * @param objStr 字符串对象
     * @param lang   语言编码
     * @return 数据库编码对应的值 string
     */
    public static String strObjToField(String objStr,String lang){
        JSONObject jsonObject = JSON.parseObject(objStr);
        return jsonObject.getString(lang);
    }
}
