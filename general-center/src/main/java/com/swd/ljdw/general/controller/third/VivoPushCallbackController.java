package com.swd.ljdw.general.controller.third;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.general.entity.pojo.third.vivo.VivoCallbackUnifiedResponseDTO;
import com.swd.ljdw.general.service.third.VivoCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * VIVO推送回调
 */
@RestController
@RequestMapping("/vivo/callback")
@Slf4j
public class VivoPushCallbackController {

    @Resource
    private VivoCallbackService<String> vivoCallbackService;

    @PostMapping("/push")
    public VivoCallbackUnifiedResponseDTO handlerCallback(@RequestBody JSONObject message) {
        log.info("【立即定位】VIVO推送回调: {}", message.toJSONString());
        return getVivoCallbackUnifiedResponseDTO(message);
    }

    @PostMapping("/push/here")
    public VivoCallbackUnifiedResponseDTO handlerHereCallback(@RequestBody JSONObject message) {
        log.info("【在这儿】VIVO推送回调: {}", message.toJSONString());
        return getVivoCallbackUnifiedResponseDTO(message);
    }

    private @NotNull VivoCallbackUnifiedResponseDTO getVivoCallbackUnifiedResponseDTO(JSONObject message) {
        if (message.isEmpty()) {
            return VivoCallbackUnifiedResponseDTO.fail("消息为空");
        }

        vivoCallbackService.dealCallback(message.toJSONString());
        return VivoCallbackUnifiedResponseDTO.success();
    }
}
