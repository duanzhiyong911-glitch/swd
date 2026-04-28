package com.swd.ljdw.device.service.init;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.device.constant.MaintainConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@Service
@Slf4j
public class InitCustomConfig {

    @Autowired
    private Environment environment;
    @PostConstruct
    private void init(){
        //平台信息配置
        String interval = environment.getProperty("maintain.car-remind.interval");
        String offsetMin = environment.getProperty("maintain.car-remind.offsetMin");
        String msgInterval = environment.getProperty("maintain.car-remind.msgInterval");
        //初始化平台
        if(CharSequenceUtil.isNotBlank(interval)
                && CharSequenceUtil.isNotBlank(offsetMin)){
            MaintainConstant.init(interval,offsetMin,msgInterval);
            log.info("平台信息配置加载成功！");
        }else {
            log.error("平台信息配置加载失败！");
        }

    }
}
