package com.swd.ljdw.multimedia.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Data
@Component
public class CplusConfig {
    @Value("${cplus.url}")
    private String url;
}
