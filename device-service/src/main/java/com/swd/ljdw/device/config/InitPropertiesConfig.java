package com.swd.ljdw.device.config;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.sharding.utils.LabelPointHistoryTableUtil;
import com.swd.ljdw.sharding.utils.VideoMachineTrafficShardingTableUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * @Description 初始化配置文件
 * @Author ZCone
 * @Since 2023/3/14 11:13
 */
@Slf4j
@Component
public class InitPropertiesConfig {

    @Autowired
    private Environment environment;

    @PostConstruct
    public void init(){
        String profiles = environment.getProperty("spring.profiles.active");
        if (CharSequenceUtil.isNotBlank(profiles)) {
            LabelPointHistoryTableUtil.init(profiles);
            VideoMachineTrafficShardingTableUtil.init(profiles);
            log.info(CharSequenceUtil.format("初始化子标签分库分表信息成功，当前环境为：{}", profiles));
        } else {
            throw new IllegalArgumentException("初始化子标签分库分表信息失败！请选择需要配置的环境：dev|test|internal(国内)|abroad(海外)");
        }
    }
}
