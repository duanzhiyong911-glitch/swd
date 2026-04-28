package com.swd.ljdw.alarm.constant;

import lombok.extern.slf4j.Slf4j;

import java.io.InputStreamReader;
import java.util.Properties;

@Slf4j
public class CnByGwLocation {

    public static String cnLocationUrl = "http://www.gpsnow.net/page/baiduPosition.html?";

    public static String gwLocationUrl = "https://maps.google.com/maps?";

    public static String TLANGUAGETRANS_LANGUAGE = "tLanguageTrans";


    static{
        Properties props = new Properties();
        try {
            props.load(new InputStreamReader(CnByGwLocation.class.getClassLoader().getResourceAsStream("location.properties"), "UTF-8"));
            if(props.getProperty("cnLocationUrl")!=null){
                cnLocationUrl=props.getProperty("cnLocationUrl");
            }
            if(props.getProperty("gwLocationUrl")!=null){
                gwLocationUrl=props.getProperty("gwLocationUrl");
            }
        } catch (Exception e) {
            log.error("加载定位地址配置文件失败",e);
        }
    }
}
