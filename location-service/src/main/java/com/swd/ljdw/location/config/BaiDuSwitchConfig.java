package com.swd.ljdw.location.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Data
@Component
public class BaiDuSwitchConfig {
    @Value("${baidu.mileage-switch}")
    private Boolean mileageSwitch;

}
