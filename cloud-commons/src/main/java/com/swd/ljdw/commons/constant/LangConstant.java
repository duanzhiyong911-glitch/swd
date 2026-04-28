package com.swd.ljdw.commons.constant;

import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zcone
 */
public class LangConstant {

    public static final String Chinese = "cn";//简体中文 zh_CN
    public static final String HongKong = "hk";//繁体中文 zh_HK
    public static final String English = "en";//英语
    public static final String Arabic = "ar";//阿拉伯语
    public static final String German = "de";//德语
    public static final String Spanish = "es";//西班牙语
    public static final String Farsi = "fa";//波斯语
    public static final String French = "fr";//法语
    public static final String Indonesian = "id";//印尼语
    public static final String Indonesian_Alisa = "yn";//数据库存储字段
    public static final String Italian = "it";//意大利语
    public static final String Portuguese = "pt";//葡萄牙语
    public static final String Russian = "ru";//俄语
    public static final String Vietnamese = "vi";//越南语
    public static final String Bengali = "bn";//孟加拉语

    public static final String He = "he";//希伯来语
    public static final String Nl = "nl";//荷兰语
    public static final String Tr = "tr";//土耳其语
    public static final String Hindi = "hindi";//印地语
    public static final String Geo = "geo";//格鲁吉亚语
    public static final String Pl = "pl";//波兰语
    public static final String Mn = "mn";//蒙古语
    public static final String Ro = "ro";//罗马尼亚语

    public static final String Sq = "sq";// 阿尔巴尼亚语
    public static final String Lo = "lo";// 老挝语
    public static final String AM = "am";// 阿姆哈拉语
    public static final String JA = "ja";// 日语
    public static final String KO = "ko";// 韩语
    public static final String MY = "my";// 缅甸语
    public static final String NO = "no";// 挪威语
    public static final String TH = "th";// 泰语


    public static String[] allLanCodes = {
            LangConstant.Chinese,
            LangConstant.HongKong,
            LangConstant.English,
            LangConstant.Arabic,
            LangConstant.German,
            LangConstant.Spanish,
            LangConstant.Farsi,
            LangConstant.French,
            LangConstant.Indonesian_Alisa,
            LangConstant.Italian,
            LangConstant.Portuguese,
            LangConstant.Russian,
            LangConstant.Vietnamese,
            LangConstant.Bengali,
            LangConstant.He,
            LangConstant.Nl,
            LangConstant.Tr,
            LangConstant.Hindi,
            LangConstant.Geo,
            LangConstant.Pl,
            LangConstant.Mn,
            LangConstant.Ro,
            LangConstant.Sq,
            LangConstant.Lo,
            LangConstant.AM,
            LangConstant.JA,
            LangConstant.KO,
            LangConstant.MY,
            LangConstant.NO,
            LangConstant.TH

    };

    private static Map<String,String> languageMapper= new HashMap<>();

    static {
        for (String lanCode : allLanCodes) {
            languageMapper.put(lanCode, lanCode);
        }
        languageMapper.put("zh_cn", "cn");
        languageMapper.put("zh-cn", "cn");
        languageMapper.put("zh_hk", "hk");
        languageMapper.put("zh_tw", "hk");
        languageMapper.put("tw", "hk");
        languageMapper.put("tr-tr", "tr");
    }

    /**
     * 获取校准后的语言code
     * @Date: 2020/11/9  16:27
     */
    public static String getLanCode(String lang) {
        lang = lang.toLowerCase();
        String langCode = languageMapper.get(lang);
        if(StringUtils.isBlank(langCode)) {
            langCode = "en";
            String[] lanCodes = {"ar|ar","de|de","es|es","fa|fa","fr|fr","in|id","it|it","pt|pt","ru|ru","vi|vi","zh|cn"};
            for(String lanCode:lanCodes) {
                String[] codePaire = lanCode.split("\\|");
                if(lang.startsWith(codePaire[0]+"_") || lang.startsWith(codePaire[0])) {
                    langCode = codePaire[1];
                    break;
                }
            }
        }
        return langCode;
    }

    public static String getLanCode(String lang,String defaultLang) {
        lang = lang.toLowerCase();
        String langCode = languageMapper.get(lang);
        if(StringUtils.isBlank(langCode)) {
            String[] lanCodes = {"ar|ar","ar|ar_ae","ar|ar_eg","ar|ar_il","ar|ar_sa",
                    "bn|bn","de|de","de|de_de","en|en","en|en_au","en|en_ca","en|en_cn",
                    "en|en_gb","en|en_in","en|en_ke","en|en_mo","en|en_my","en|en_ng","en|en_nz",
                    "en|en_ph","en|en_us","en|en_za","en|en_zg","es|es","es|es_ar","es|es_es",
                    "es|es_mx","es|es_py","es|es_us","fa|fa","fa|fa_ir","fr|fr","fr|fr_cm","fr|fr_fr",
                    "fr|fr_sn","he|he","it|it","it|it_it","nl|nl","pt|pt","pt|pt-br","pt|pt_br","ru|ru",
                    "ru|ru_ru","tr|tr-tr","vi|vi","cn|zh-cn","hk|zh-hk","hk|zh-tw","cn|zh_cn",
                    "hk|zh_hk","hk|zh_my","hk|zh_sg","hk|zh_tw","hk|zh_vn","hk|zh_al_#hans",
                    "hk|zh_ar_#hans","hk|zh_az_#hans","cn|zh_cn","cn|zh_cn_#hans","hk|zh_hk",
                    "hk|zh_hk_#hant","hk|zh_mo_#hans","hk|zh_my_#hans","hk|zh_om_#hans","hk|zh_ru_#hans",
                    "hk|zh_tw","hk|zh_tw_#hant"};
            for(String langMap:lanCodes) {
                String[] codePaire = langMap.split("\\|");
                if(lang.equals(codePaire[1])) {
                    langCode = codePaire[0];
                    break;
                }
            }
        }
        if(StringUtils.isBlank(langCode)) {
            return defaultLang;
        }
        return langCode;
    }

    /**
     * 翻译特用：获取校准后的语言code
     * */
    public static String getTransLanCode(String lang){
        lang = StringUtils.isEmpty(lang) ? "cn" : lang;
        lang = "id".equals(lang) ? "yn" : lang;
        lang = LangConstant.getLanCode(lang);
        return lang;
    }

    /**
     * 获取现有的校准后的语言
     * @param langParam 传入语言参数
     * @return
     */
    public static String getFixLang(String langParam) {
        if (StrUtil.isBlank(langParam)) {
            return null;
        }
        langParam = langParam.toLowerCase();
        return languageMapper.get(langParam); // 可以为空
    }

}
