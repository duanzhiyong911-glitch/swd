package com.swd.ljdw.general.controller.third;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.general.entity.pojo.third.xiaomi.XiaomiCallbackUnifiedResponseDTO;
import com.swd.ljdw.general.service.third.XiaomiCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 小米推送回调
 */
@RestController
@RequestMapping("/xiaomi/callback")
@Slf4j
public class XiaomiPushCallbackController {

    @Resource
    private XiaomiCallbackService<String> xiaomicallbackservice;

    @PostMapping("/push")
    public XiaomiCallbackUnifiedResponseDTO handlerCallback(String data) {
        log.info("【立即定位】小米推送回调: {}", data);
        return getXiaomiCallbackUnifiedResponseDTO(data);
    }

    @PostMapping("/push/here")
    public XiaomiCallbackUnifiedResponseDTO handlerHereCallback(String data) {
        log.info("【在这儿】小米推送回调: {}", data);
        return getXiaomiCallbackUnifiedResponseDTO(data);
    }

    private @NotNull XiaomiCallbackUnifiedResponseDTO getXiaomiCallbackUnifiedResponseDTO(String data) {
        try {
            // 校验
            if (data == null || JSONObject.parseObject(data).isEmpty()) {
                return XiaomiCallbackUnifiedResponseDTO.fail("数据为空");
            }
        } catch (Exception e) {
            log.error("小米推送回调数据解析失败", e);
            return XiaomiCallbackUnifiedResponseDTO.fail(e.getMessage());
        }

        xiaomicallbackservice.dealCallback(data);
        return XiaomiCallbackUnifiedResponseDTO.success();
    }
}
