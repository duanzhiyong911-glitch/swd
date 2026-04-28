package com.swd.ljdw.multimedia.service.videoUploadStrategy;

import com.swd.ljdw.commons.constant.MachineTypeID;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description VideoUploadStrategyFactory
 * @Author wangyi
 * @Date 2024-07-08
 */
@Component
public class VideoUploadStrategyFactory implements ApplicationContextAware {
    
    private ApplicationContext applicationContext;
    
    private final Map<Integer, String> MAP = new HashMap<>();
    
    /**
     * 初始化上传策略映射关系
     */
    @PostConstruct
    public void init() {
        MAP.put(MachineTypeID.CVA1, "v5UploadStrategy");
        MAP.put(MachineTypeID.CVA2, "v5UploadStrategy");
        MAP.put(MachineTypeID.V5, "v5UploadStrategy");
        MAP.put(MachineTypeID.V5Pro, "v5UploadStrategy");
        MAP.put(MachineTypeID.V6, "v6UploadStrategy");
        MAP.put(MachineTypeID.V6S, "v6SUploadStrategy");
        MAP.put(MachineTypeID.V6PRO, "v6UploadStrategy");
        MAP.put(MachineTypeID.V7, "v7UploadStrategy");
        MAP.put(MachineTypeID.V7PRO, "v7ProUploadStrategy");
        MAP.put(MachineTypeID.V8, "v8UploadStrategy");
        MAP.put(MachineTypeID.V8PRO, "v8UploadStrategy");
    }
    
    public VideoUploadStrategy getVideoUploadStrategy(Integer machineType) {
        if (MAP.containsKey(machineType)) {
            return applicationContext.getBean(MAP.get(machineType), AbstractVideoUploadStrategy.class);
        }
        return applicationContext.getBean("defaultUploadStrategy", AbstractVideoUploadStrategy.class);
    }
    
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
