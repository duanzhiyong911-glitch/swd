package com.swd.ljdw.gateway.filter;

import com.swd.ljdw.gateway.service.InternationalizationService;
import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Publisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

import static org.springframework.cloud.gateway.filter.NettyWriteResponseFilter.WRITE_RESPONSE_FILTER_ORDER;

/**
 * 响应统一过滤器
 * @author ivanhuang
 */
@Slf4j
@Component
public class ResponseGlobalFilter implements GlobalFilter, Ordered {

    @Autowired
    private InternationalizationService internationalizationService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpResponse originalResponse = exchange.getResponse();
        // Content-type:
        //application/json
        String lang = exchange.getRequest().getHeaders().getFirst("Accept-Language");
        ServerHttpResponseDecorator decoratedResponse = new ServerHttpResponseDecorator(originalResponse) {
            @Override
            public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
                String contentType = originalResponse.getHeaders().getFirst("Content-Type");
                if ("application/json".equals(contentType)){
                    if (body instanceof Flux) {
                        Flux<? extends DataBuffer> flux = (Flux<? extends DataBuffer>) body;
                        return super.writeWith(flux.buffer().map(dataBuffers -> {
                            DataBufferFactory dataBufferFactory = new DefaultDataBufferFactory();
                            //dataBuffer合并成一个，解决获取结果不全问题
                            DataBuffer join = dataBufferFactory.join(dataBuffers);
                            byte[] content = new byte[join.readableByteCount()];
                            join.read(content);
                            //formatResponse对获取的结果进行修改，可根据自身业务需求做修改
                            String response = new String(content, StandardCharsets.UTF_8);
                            response = internationalizationService.internationalize(response, lang);
                            log.debug("response body : {},lang:{},contentType:{}" , response, lang, contentType);
                            //修改响应结果长度
                            byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
                            originalResponse.getHeaders().setContentLength(responseBytes.length);
                            return dataBufferFactory.wrap(responseBytes);
                        }));
                    }
                }
                return super.writeWith(body);
            }
        };
        return chain.filter(exchange.mutate().response(decoratedResponse).build());
    }

    @Override
    public int getOrder() {
        return -60;
    }
}
