package com.swd.ljdw.commons.constant;

import lombok.Getter;

import java.util.*;

/**
 * @author LSY
 * @since 2023/9/8
 */
@Getter
public enum LangEnum {
    /** 中文 */
    CN("cn", Arrays.asList("cn","zh_cn","zh_CN","zh-CN","zh-cn")),
    /** 繁体 */
    HK("hk", Arrays.asList("hk","zh_hk","zh_HK","tw","zh_TW")),
    /** 阿拉伯语 */
    AR("ar", Collections.singletonList("ar")),
    /** 德语 */
    DE("de", Collections.singletonList("de")),
    /** 西班牙语 */
    ES("es", Collections.singletonList("es")),
    /** 波斯语 */
    FA("fa", Collections.singletonList("fa")),
    /** 法语 */
    FR("fr", Collections.singletonList("fr")),
    /** 印尼语 */
    YN("yn", Arrays.asList("yn","id")),
    /** 意大利语 */
    IT("it", Collections.singletonList("it")),
    /** 葡萄牙语 */
    PT("pt", Arrays.asList("pt","pt-BR")),
    /** 俄语 */
    RU("ru", Collections.singletonList("ru")),
    /** 越南语 */
    VI("vi", Collections.singletonList("vi")),
    /** 英语 */
    EN("en", Collections.singletonList("en")),
    /** 孟加拉语 */
    BN("bn", Arrays.asList("bn","bg")),

    /**荷兰语*/
    NL ("nl", Arrays.asList("nl")),
    /**土耳其语*/
    TR ("tr", Arrays.asList("tr")),
    /**印地语*/
    HINDI ("hindi", Arrays.asList("hindi")),
    /**格鲁吉亚语*/
    GEO ("geo", Arrays.asList("geo")),
    /**波兰语*/
    PL ("pl", Arrays.asList("pl")),
    /**蒙古语*/
    MN ("mn", Arrays.asList("mn")),
    /**罗马尼亚语*/
    RO ("ro", Arrays.asList("ro")),
    /**阿尔巴尼亚语*/
    SQ ("sq", Arrays.asList("sq")),
    /**老挝语*/
    LO ("lo", Arrays.asList("lo")),
    /**阿姆哈拉语*/
    AM ("am", Arrays.asList("am")),
    /**
     * 日语
     */
    JA ("ja", Arrays.asList("ja")),
    /**
     * 韩语
     */
    KO ("ko", Arrays.asList("ko")),
    /**
     * 缅甸语
     */
    MY ("my", Arrays.asList("my")),
    /**
     * 挪威语
     */
    NO ("no", Arrays.asList("no")),
    /**
     * 泰语
     */
    TH ("th", Arrays.asList("th"))
    ;

    /** 平台统一规范 */
    private final String normalizeLang;
    /** 语言变种列表 */
    private final List<String> langVariantList;

    private static final Map<String, String> VARIANT_NORMALIZE_MAP;

    static {
        Map<String, String> temp = new HashMap<>();
        for (LangEnum langEnum : LangEnum.values()) {
            String normalize = langEnum.getNormalizeLang();
            langEnum.getLangVariantList()
                    .forEach(variant -> temp.put(variant, normalize));
        }
        VARIANT_NORMALIZE_MAP = Collections.unmodifiableMap(temp);
    }

    LangEnum(String normalizeLang, List<String> langVariantList) {
        this.normalizeLang = normalizeLang;
        this.langVariantList = langVariantList;
    }

    public static String getByLang(String lang) {
        return VARIANT_NORMALIZE_MAP.get(lang);
    }
}
