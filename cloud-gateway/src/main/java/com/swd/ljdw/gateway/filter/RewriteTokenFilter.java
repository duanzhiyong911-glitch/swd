package com.swd.ljdw.gateway.filter;

import com.swd.ljdw.gateway.constant.NotAuthUrlProperties;
import com.swd.ljdw.gateway.util.ParamUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.event.EnableBodyCachingEvent;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FormFieldPart;
import org.springframework.http.codec.multipart.Part;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;

/**
 * @author LSY
 * @since 2025/6/20
 */
@Component
@Slf4j
public class RewriteTokenFilter implements GlobalFilter, Ordered, ApplicationEventPublisherAware {
    @Autowired
    private RouteLocator routeLocator;
    @Resource
    private NotAuthUrlProperties notAuthUrlProperties;

    private static final String B_ENTPOINT = "/web-service";

    private ApplicationEventPublisher publisher;

    private static final Mono<MultiValueMap<String, Part>> EMPTY_MULTIPART_DATA =
            Mono.just(CollectionUtils.unmodifiableMultiValueMap(new LinkedMultiValueMap<String, Part>(0)))
                    .cache();

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @PostConstruct
    public void init(){
        routeLocator.getRoutes().subscribe(route -> {
            EnableBodyCachingEvent enableBodyCachingEvent = new EnableBodyCachingEvent(this, route.getId());
            publisher.publishEvent(enableBodyCachingEvent);
        });
    }


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 非form-data请求直接跳过当前filter逻辑
        HttpHeaders oriHeaders = exchange.getRequest().getHeaders();
        MediaType contentType = oriHeaders.getContentType();
        if (!MediaType.MULTIPART_FORM_DATA.isCompatibleWith(contentType)) {
            log.debug("RewriteTokenFilter 跳过非 form-data 请求");
            return chain.filter(exchange);
        }

        String path = exchange.getRequest().getURI().getPath();
        boolean containsPath = notAuthUrlProperties.getOpenApiUri().contains(path.replace(B_ENTPOINT, ""));
        if (!containsPath) {
            log.debug("RewriteTokenFilter 跳过非openApi接口请求");
            return chain.filter(exchange);
        }

        // 创建新的 HttpHeaders 用于 添加token
//        HttpHeaders headers = new HttpHeaders();
//        headers.putAll(exchange.getRequest().getHeaders());
        HttpHeaders headers = HttpHeaders.writableHttpHeaders(exchange.getRequest().getHeaders());
        ServerHttpRequestDecorator decorator = new ServerHttpRequestDecorator(exchange.getRequest()) {
            @Override
            public HttpHeaders getHeaders() {
                return headers;
            }
        };

        return initMultipartData(decorator)
                .flatMap(formData -> {
                    List<Part> partList = formData.get("token");
                    if (CollectionUtils.isEmpty(partList)) {
                        return chain.filter(exchange.mutate().request(decorator).build());
                    }
                    String token = partList.stream()
                            .filter(FormFieldPart.class::isInstance)
                            .map(part -> ((FormFieldPart) part).value())
                            .findFirst()
                            .orElse(null);
                    log.debug("token: {}", token);

                    // 添加token
                    if (StringUtils.isNotBlank(token)) {
                        headers.add("token", token);
                    }
                    log.debug("headers: {}", headers);

                    return chain.filter(exchange.mutate().request(decorator).build());
                });

    }

    private static Mono<MultiValueMap<String, Part>> initMultipartData(ServerHttpRequest request) {
        try {
            MediaType contentType = request.getHeaders().getContentType();
            if (MediaType.MULTIPART_FORM_DATA.isCompatibleWith(contentType)) {
                return ParamUtils.initMultipartData(request);
            }
        }
        catch (InvalidMediaTypeException ex) {
            // Ignore
        }
        return EMPTY_MULTIPART_DATA;
    }

    @Override
    public int getOrder() {
        return -30;
    }
}
