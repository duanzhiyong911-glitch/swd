package com.swd.ljdw.gateway.util;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * @author xJh
 * @since  2025/12/24
 * <p>
 *     返回信息构造工具类
 *     后续可用ErrorWebExceptionHandler代替统一封装
 * </p>
 **/
public class ResponseUtils {


    // 无权限返回Json
    public static Mono<Void> writeErrorUnAuth(ServerHttpResponse response, String code, String msg) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> result = new HashMap<>();
        result.put("ret", 0);
        result.put("code", code);
        result.put("msg", msg);
        result.put("success", false);

        try {
            byte[] bytes = new ObjectMapper().writeValueAsBytes(result);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException ex) {
            return Mono.error(ex);
        }
    }
}
