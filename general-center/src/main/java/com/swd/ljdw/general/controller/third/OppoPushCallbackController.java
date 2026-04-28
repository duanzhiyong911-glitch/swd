package com.swd.ljdw.general.controller.third;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.general.entity.pojo.third.oppo.OppoCallbackUnifiedResponseDTO;
import com.swd.ljdw.general.service.mq.remote.oppo.callback.dto.OppoCallbackPushMessageDTO;
import com.swd.ljdw.general.service.third.OppoCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * OPPO推送回调
 */
@RestController
@RequestMapping("/oppo/callback")
@Slf4j
public class OppoPushCallbackController {

    @Resource
    private OppoCallbackService<List<OppoCallbackPushMessageDTO>> oppoCallbackService;

    @PostMapping("/push")
    public OppoCallbackUnifiedResponseDTO handlerCallback(@RequestBody List<OppoCallbackPushMessageDTO> messages) {
        log.info("【立即定位】OPPO推送回调: {}", JSON.toJSONString(messages));
        return getOppoCallbackUnifiedResponseDTO(messages);
    }

    @PostMapping("/push/here")
    public OppoCallbackUnifiedResponseDTO handlerHereCallback(@RequestBody List<OppoCallbackPushMessageDTO> messages) {
        log.info("【在这儿】OPPO推送回调: {}", JSON.toJSONString(messages));
        return getOppoCallbackUnifiedResponseDTO(messages);
    }

    private @NotNull OppoCallbackUnifiedResponseDTO getOppoCallbackUnifiedResponseDTO(List<OppoCallbackPushMessageDTO> messages) {
        if (messages == null || messages.isEmpty()) {
            return OppoCallbackUnifiedResponseDTO.fail("推送消息为空");
        }

        oppoCallbackService.dealCallback(messages);
        return OppoCallbackUnifiedResponseDTO.success();
    }
}
