package com.swd.ljdw.general.controller.third;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.general.entity.pojo.third.huawei.HuaweiCallbackUnifiedResponseDTO;
import com.swd.ljdw.general.service.mq.remote.huawei.callback.dto.HuaweiCallbackPushMessageDTO;
import com.swd.ljdw.general.service.mq.remote.huawei.config.HuaweiConfig;
import com.swd.ljdw.general.service.third.HuaweiCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Objects;

/**
 * 华为推送回调
 */
@RestController
@RequestMapping("/hw/callback")
@Slf4j
public class HuaweiPushCallbackController {

    private static final String CALLBACK_HEADER_ID = "X-HUAWEI-CALLBACK-ID";

    private static final String LJDW_INTERNAL_CLIENT = "client1";
    private static final String HERE_INTERNAL_CLIENT = "client7";

    @Resource
    private HuaweiConfig huaweiConfig;

    @Resource
    private HuaweiCallbackService<HuaweiCallbackPushMessageDTO> huaweiCallbackService;

    @PostMapping("/push")
    public HuaweiCallbackUnifiedResponseDTO handlerCallback(HttpServletRequest request, @RequestBody HuaweiCallbackPushMessageDTO requestBody) {
        log.info("【立即定位】华为推送回调: requestBody: {}", JSON.toJSONString(requestBody));
        return getHuaweiCallbackUnifiedResponseDTO(request, requestBody, huaweiConfig.getClients().get(LJDW_INTERNAL_CLIENT));
    }

    @PostMapping("/push/here")
    public HuaweiCallbackUnifiedResponseDTO handlerHereCallback(HttpServletRequest request, @RequestBody HuaweiCallbackPushMessageDTO requestBody) {
        log.info("【在这儿】华为推送回调: requestBody: {}", JSON.toJSONString(requestBody));
        return getHuaweiCallbackUnifiedResponseDTO(request, requestBody, huaweiConfig.getClients().get(HERE_INTERNAL_CLIENT));
    }

    private @NotNull HuaweiCallbackUnifiedResponseDTO getHuaweiCallbackUnifiedResponseDTO(HttpServletRequest request, HuaweiCallbackPushMessageDTO requestBody, HuaweiConfig.HuaweiAccountConfig clientConfig) {
        //timestamp=902934;nonce=32312324;value=E4YeO*********************QXF+c=
        String header = request.getHeader(CALLBACK_HEADER_ID);

        if (StrUtil.isBlank(header)) {
            log.error("华为推送回调: header is null");
            return HuaweiCallbackUnifiedResponseDTO.fail("header is null");
        }

        if (clientConfig == null) {
            log.error("华为推送回调: clientConfig is null");
            return HuaweiCallbackUnifiedResponseDTO.success();
        }

        log.info("华为推送回调: header: {}, body: {}", header, JSON.toJSONString(requestBody));

        //解析header
        StringBuilder sb = new StringBuilder();
        String headerSignature = parseHeader(header, sb, clientConfig);

        // 签名验证
        if (verifySignature(sb, headerSignature, clientConfig)) {
            log.info(">>>>>>>>>>华为推送回调签名验证成功<<<<<<<<<<<");
            huaweiCallbackService.dealCallback(requestBody);
        } else {
            // 签名验证失败
            log.error(">>>>>>>>>>华为推送回调签名验证失败<<<<<<<<<<<");
            return HuaweiCallbackUnifiedResponseDTO.fail("签名验证失败");
        }
        return HuaweiCallbackUnifiedResponseDTO.success();
    }

    /**
     * 解析header，返回value签名
     *
     * @param header
     * @param sb
     * @param clientConfig
     * @return
     */
    private String parseHeader(String header, StringBuilder sb, HuaweiConfig.HuaweiAccountConfig clientConfig) {
        int valueIndex = header.indexOf("value=");
        //value=后面部分
        String signature = header.substring(valueIndex + 6);
        //value=前面部分： timestamp=1719216995207;nonce=32312324
        String[] pairs = header.substring(0, valueIndex - 1).split(";");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                sb.append(keyValue[1]);
            }
        }
        sb.append(clientConfig.getCbUser());
        return signature;
    }

    private boolean verifySignature(StringBuilder sb, String headerSignature, HuaweiConfig.HuaweiAccountConfig clientConfig) {
        String signature = "";
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            // 老旧版本的回执配置密钥使用secret.getBytes(UTF_8)，新的回执配置密钥使用base64编码
            SecretKeySpec key = new SecretKeySpec(Base64.getDecoder().decode(clientConfig.getCbSecret()), "HmacSHA256");
            mac.init(key);
            byte[] encodeV = mac.doFinal(sb.toString().getBytes(StandardCharsets.UTF_8));
            signature = Base64.getEncoder().encodeToString(encodeV);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("华为推送回执签名验证失败", e);
        }

        return Objects.equals(signature, headerSignature);
    }
}
