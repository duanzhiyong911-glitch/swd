package com.swd.ljdw.user.config.properties;



/**
 * @author LSY
 * @since 2022/7/5
 */
public class BaiduApiProperties {
    /** 用户唯一表示，ak */
    public static String KEY;

    public static String URL;

    public static void init(String inKey,String inUrl){
        KEY=inKey;
        URL=inUrl;
    }
}
