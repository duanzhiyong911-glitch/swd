package com.swd.ljdw.alarm.service;

import com.swd.ljdw.api.feign.general.RemoteLanguageTransService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @author lrk
 * @date 2025/5/29
 */
public abstract class AbstractEventHandleLogConvertService<T> implements InitializingBean {

    protected Class<T> clazz;

    @Autowired
    protected RemoteLanguageTransService remoteLanguageTransService;

    public abstract void setClass();

    public abstract String convert(String lang, Map<String, String> paramMap, String content);

}
