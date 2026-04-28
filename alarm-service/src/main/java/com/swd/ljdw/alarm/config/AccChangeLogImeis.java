package com.swd.ljdw.alarm.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "acc.change.log")
public class AccChangeLogImeis {
    private List<String> imeis;
}
