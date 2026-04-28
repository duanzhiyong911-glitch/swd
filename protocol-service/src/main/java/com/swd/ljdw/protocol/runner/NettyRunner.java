package com.swd.ljdw.protocol.runner;

import com.swd.ljdw.protocol.config.ProtocolProperties;
import com.swd.ljdw.protocol.config.ProtocolProperty;
import com.swd.ljdw.protocol.util.ServerChannelUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author LSY
 * @since 2022/2/17
 */
@Slf4j
@Component
public class NettyRunner implements ApplicationRunner, ApplicationListener<ContextClosedEvent>, ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Autowired
    private ProtocolProperties protocolProperties;

    @Override
    public void run(ApplicationArguments args) {
        List<ProtocolProperty> protocolPropertyList = Optional.ofNullable(this.protocolProperties)
                .map(ProtocolProperties::getProtocols)
                .orElseGet(ArrayList::new);
        for (ProtocolProperty protocolProperty : protocolPropertyList) {
            ServerChannelUtil.newServerChannel(applicationContext, protocolProperty);
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        log.info("关闭服务");
        ServerChannelUtil.closeAllServerChannel();
    }
}
