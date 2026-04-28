package com.swd.ljdw.device.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "video.channel")
public class VideoChannelFunctionIdConfig {

    private List<Integer> playbackFunctionIds;

    private List<Integer> liveVideoFunctionIds;
}
