package com.swd.ljdw.gateway.filter;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swd.ljdw.commons.enums.Env;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.gateway.constant.ClientTypeConstant;
import com.swd.ljdw.gateway.constant.NotAuthUrlProperties;
import com.swd.ljdw.gateway.service.InternationalizationService;
import com.swd.ljdw.gateway.util.ExceptionUtils;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * @Description 对外API的全局过滤器
 * @Author wangyi
 * @Date 2025-01-14
 */
@Component
@Slf4j
public class OpenApiGlobalFilter implements GlobalFilter, Ordered {
    
    @Resource
    private NotAuthUrlProperties notAuthUrlProperties;
    
    private static final String B_ENTPOINT = "/web-service";
    private static final String SUFFIX = ".do";
    private static final String API_ENTPOINT = "/api";
    private static final String OPEN_API_ENTPOINT = "/openapi";
    
    @Autowired
    private ObjectMapper objectMapper;
    @Value("${spring.profiles.active}")
    private String environment;
    @Autowired
    private InternationalizationService internationalizationService;
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpResponse originalResponse = exchange.getResponse();
        String lang = exchange.getRequest().getHeaders().getFirst("Accept-Language");
        String path = exchange.getRequest().getURI().getPath();
        String clienttype = exchange.getRequest().getHeaders().getFirst("clienttype");
        String jwt = exchange.getRequest().getHeaders().getFirst("token");
        // 拦截B端接口，直接报错
        if (!path.startsWith(B_ENTPOINT)) {
            // 不带 web-service前缀 这里进来的是saas的app/pc的请求，都是带有clienttype
            if (StringUtils.isBlank(clienttype) && !shouldSkip(exchange.getRequest().getURI().getPath())){
                return getToast(originalResponse, lang);
            }
            return chain.filter(exchange);
        } else {
            // 请求web-service前缀的 && 带了clienttype接口 && token长度大于300，也禁用。
            if (StringUtils.isNotBlank(clienttype) && StringUtils.isNotBlank(jwt) && jwt.length() > 300){
                return getToast(originalResponse, lang);
            }
        }
        if (Boolean.TRUE.equals(notAuthUrlProperties.getTokenLengthFlag())||
                Env.ABROAD_DEV.getEnv().equals(environment)||
                Env.ABROAD_TEST.getEnv().equals(environment)||
                Env.ABROAD_PRE.getEnv().equals(environment)||
                Env.ABROAD_PROD.getEnv().equals(environment)){

            String extractToken = extractTokenFromHeader(exchange);
            if (StringUtils.isBlank(extractToken)){
                extractToken = extractTokenFromQueryParams(exchange);
            }
            if (StringUtils.isBlank(extractToken) || extractToken.length() > 300){
                // general
                if (path.startsWith(B_ENTPOINT + API_ENTPOINT)) {
                    path = path.replace(B_ENTPOINT, "");
                    path = path.replace(SUFFIX, "");
                } else {
                    path = path.replace(B_ENTPOINT, OPEN_API_ENTPOINT);
                    path = path.replace(SUFFIX, "");
                }
            } else {
                // web/video
                if (path.startsWith(B_ENTPOINT)) {
                    path = path.replace(B_ENTPOINT, "");
                    path = path.replace(SUFFIX, "");
                }
            }
        } else {
            // 国内环境
            if (!checkPath(exchange)) {
                log.info("B端接口被拦截：{}", path);
                String responseBody = ExceptionUtils.getApiExceptionString(originalResponse, lang, ErrorTranslateCode.PLEASE_UPDATE_VERSION);
                return originalResponse.writeWith(Mono.just(originalResponse.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8))));
            }
            // 拼接并放行OpenApi接口
            if (path.startsWith(B_ENTPOINT + API_ENTPOINT)) {
                path = path.replace(B_ENTPOINT, "");
                path = path.replace(SUFFIX, "");
            } else {
                path = path.replace(B_ENTPOINT, OPEN_API_ENTPOINT);
                path = path.replace(SUFFIX, "");
            }
        }
        exchange = exchange.mutate().request(
                exchange.getRequest().mutate().path(path).build()
        ).build();

//        String service = exchange.getAttribute("service");
//        URI originalUri = exchange.getRequest().getURI();
//        URI newUri = UriComponentsBuilder.fromUri(originalUri)
//                .replacePath(path)
//                .host(service)
//                .build(true)
//                .toUri();
//
//         exchange = exchange.mutate().request(
//                 exchange.getRequest().mutate()
//                 .uri(newUri)
//                 .build()
//         ).build();

        if (StringUtil.isNotBlank(extractTokenFromHeader(exchange))) {
            return chain.filter(exchange);
        }
        ServerWebExchange finalExchange = exchange;
        Mono<String> tokenStringMono = extractToken(finalExchange);
        return tokenStringMono
                .defaultIfEmpty("")
                .flatMap(token -> {
                    if (StringUtil.isNotBlank(token)) {
                        // 如果提取到 token，则将其添加到请求头中
                        ServerHttpRequest mutatedRequest = finalExchange.getRequest().mutate()
                                .header("token", token) // 自定义请求头
                                .build();
                        // 构建新的 exchange 对象
                        ServerWebExchange mutatedExchange = finalExchange.mutate()
                                .request(mutatedRequest)
                                .build();
                        // 放行请求
                        return chain.filter(mutatedExchange);
                    } else {
                        return chain.filter(finalExchange);
                    }
                });
    }

    private boolean shouldSkip(String currentUrl) {
        if (StringUtils.isNotBlank(currentUrl) && currentUrl.contains("websocket")){
            return true;
        }
        PathMatcher pathMatcher = new AntPathMatcher();
        for (String skipPath : notAuthUrlProperties.getOpenApiShouldSkipUrls()) {
            if (pathMatcher.match(skipPath, currentUrl)) {
                return true;
            }
        }
        return false;
    }

//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
//        ServerHttpResponse originalResponse = exchange.getResponse();
//        String lang = exchange.getRequest().getHeaders().getFirst("Accept-Language");
//        String path = exchange.getRequest().getURI().getPath();
//
//        // 拦截B端接口，直接放行非 B_ENTPOINT 请求
//        if (!path.startsWith(B_ENTPOINT)) {
//            return chain.filter(exchange);
//        }
//
//        // 创建副本供 lambda 使用
//        ServerWebExchange finalExchange = exchange;
//        String initialPath = path;
//
//        // 获取 token（优先 header -> query -> form-data）
//        Mono<String> tokenMono = Mono.justOrEmpty(extractTokenFromHeader(finalExchange))
//                .switchIfEmpty(Mono.defer(() -> Mono.justOrEmpty(extractTokenFromQueryParams(finalExchange))))
//                .switchIfEmpty(extractTokenFromFormData(finalExchange));
//
//        return tokenMono.flatMap(token -> {
//            log.info("海外环境openApi：{}，extractToken：{}", initialPath, token);
//            String newPath = initialPath;
//            // 根据 token 长度决定如何处理 path
//            if (StringUtils.isNotBlank(token) && token.length() > 300) {
//                if (initialPath.startsWith(B_ENTPOINT + API_ENTPOINT)) {
//                    newPath = initialPath.replace(B_ENTPOINT, "").replace(SUFFIX, "");
//                } else {
//                    newPath = initialPath.replace(B_ENTPOINT, OPEN_API_ENTPOINT).replace(SUFFIX, "");
//                }
//            } else {
//                if (initialPath.startsWith(B_ENTPOINT)) {
//                    newPath = initialPath.replace(B_ENTPOINT, "").replace(SUFFIX, "");
//                }
//            }
//            // 修改请求路径
//            ServerWebExchange mutatedExchange = finalExchange.mutate()
//                    .request(finalExchange.getRequest().mutate().header("token", token).path(newPath).build())
//                    .build();
//
//            // 国内/海外判断逻辑
//            if (Boolean.TRUE.equals(notAuthUrlProperties.getTokenLengthFlag()) ||
//                    Env.ABROAD_DEV.getEnv().equals(environment) ||
//                    Env.ABROAD_TEST.getEnv().equals(environment) ||
//                    Env.ABROAD_PRE.getEnv().equals(environment) ||
//                    Env.ABROAD_PROD.getEnv().equals(environment)) {
//
//                return chain.filter(mutatedExchange);
//            } else {
//                if (!checkPath(mutatedExchange)) {
//                    log.info("B端接口被拦截：{}", newPath);
//                    String responseBody = ExceptionUtils.getApiExceptionString(originalResponse, lang, ErrorTranslateCode.PLEASE_UPDATE_VERSION);
//                    return originalResponse.writeWith(Mono.just(originalResponse.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8))));
//                }
//                // 再次处理国内 path
//                if (newPath.startsWith(B_ENTPOINT + API_ENTPOINT)) {
//                    newPath = newPath.replace(B_ENTPOINT, "").replace(SUFFIX, "");
//                } else {
//                    newPath = newPath.replace(B_ENTPOINT, OPEN_API_ENTPOINT).replace(SUFFIX, "");
//                }
//                mutatedExchange = mutatedExchange.mutate()
//                        .request(mutatedExchange.getRequest().mutate().header("token", token).path(newPath).build())
//                        .build();
//                return chain.filter(mutatedExchange);
//            }
//        });
//    }

//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
//        ServerHttpResponse originalResponse = exchange.getResponse();
//        String lang = exchange.getRequest().getHeaders().getFirst("Accept-Language");
//        String path = exchange.getRequest().getURI().getPath();
//
//        if (!path.startsWith(B_ENTPOINT)) {
//            return chain.filter(exchange);
//        }
//
//        // 缓存 body，防止后续转发失败
//        return ServerWebExchangeUtils.cacheRequestBody(exchange, request -> {
//            return DataBufferUtils.join(request.getBody())
//                    .map(dataBuffer -> {
//                        byte[] bytes = new byte[dataBuffer.readableByteCount()];
//                        dataBuffer.read(bytes);
//                        DataBufferUtils.release(dataBuffer);
//
//                        String body = new String(bytes, StandardCharsets.UTF_8);
//                        log.info("Cached body for forwarding: {}", body);
//                        return body;
//                    });
//        }).then(Mono.defer(() -> {
//            Mono<String> tokenMono = Mono.justOrEmpty(extractTokenFromHeader(exchange))
//                    .switchIfEmpty(Mono.defer(() -> Mono.justOrEmpty(extractTokenFromQueryParams(exchange))))
//                    .switchIfEmpty(extractTokenFromFormData(exchange));
//
//            return tokenMono.flatMap(token -> {
//                log.info("海外环境openApi：{}，extractToken：{}", path, token);
//                String newPath = path;
//                if (StringUtils.isNotBlank(token) && token.length() > 300) {
//                    if (path.startsWith(B_ENTPOINT + API_ENTPOINT)) {
//                        newPath = path.replace(B_ENTPOINT, "").replace(SUFFIX, "");
//                    } else {
//                        newPath = path.replace(B_ENTPOINT, OPEN_API_ENTPOINT).replace(SUFFIX, "");
//                    }
//                } else {
//                    if (path.startsWith(B_ENTPOINT)) {
//                        newPath = path.replace(B_ENTPOINT, "").replace(SUFFIX, "");
//                    }
//                }
//
//                ServerWebExchange mutatedExchange = exchange.mutate()
//                        .request(exchange.getRequest().mutate()
//                                .header("token", token)
//                                .path(newPath)
//                                .build())
//                        .build();
//
//                if (Boolean.TRUE.equals(notAuthUrlProperties.getTokenLengthFlag()) ||
//                        Env.ABROAD_DEV.getEnv().equals(environment) ||
//                        Env.ABROAD_TEST.getEnv().equals(environment) ||
//                        Env.ABROAD_PRE.getEnv().equals(environment) ||
//                        Env.ABROAD_PROD.getEnv().equals(environment)) {
//
//                    log.info("Final request URL: {}", mutatedExchange.getRequest().getURI());
//                    log.info("Final headers: {}", mutatedExchange.getRequest().getHeaders());
//                    log.info("Final method: {}", mutatedExchange.getRequest().getMethodValue());
//
//                    return chain.filter(mutatedExchange);
//                } else {
//                    if (!checkPath(mutatedExchange)) {
//                        String responseBody = ExceptionUtils.getApiExceptionString(originalResponse, lang, ErrorTranslateCode.PLEASE_UPDATE_VERSION);
//                        return originalResponse.writeWith(Mono.just(originalResponse.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8))));
//                    }
//
//                    if (newPath.startsWith(B_ENTPOINT + API_ENTPOINT)) {
//                        newPath = newPath.replace(B_ENTPOINT, "").replace(SUFFIX, "");
//                    } else {
//                        newPath = newPath.replace(B_ENTPOINT, OPEN_API_ENTPOINT).replace(SUFFIX, "");
//                    }
//
//                    mutatedExchange = mutatedExchange.mutate()
//                            .request(mutatedExchange.getRequest().mutate()
//                                    .header("token", token)
//                                    .path(newPath)
//                                    .build())
//                            .build();
//
//                    return chain.filter(mutatedExchange);
//                }
//            });
//        }));
//    }


    private Mono<Void> getToast(ServerHttpResponse originalResponse, String lang){
        // TODO 国际化
        String responseBody = "{\"ret\": 0, \"code\": \"10006\", \"transCode\": \"10260\", \"msg\": \"无权限，无法调用\", \"success\": false}";
        String internationalize = internationalizationService.internationalize(responseBody, lang);
        DataBuffer buffer = originalResponse.bufferFactory().wrap(internationalize.getBytes(StandardCharsets.UTF_8));
        originalResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
        originalResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        return originalResponse.writeWith(Mono.just(buffer));
    }


    /**
     * 异步提取 token 方法（保留原样）
     */
    private Mono<String> extractTokenFromFormData(ServerWebExchange exchange) {
        HttpHeaders headers = exchange.getRequest().getHeaders();
        MediaType contentType = headers.getContentType();

        if (MediaType.APPLICATION_FORM_URLENCODED.isCompatibleWith(contentType)) {
            return exchange.getFormData()
                    .map(formData -> formData.getFirst("token"));
        } else if (MediaType.MULTIPART_FORM_DATA.isCompatibleWith(contentType)) {

            // 获取 boundary
            String boundary = getBoundary(contentType).orElse(null);
            if (boundary == null) {
                return Mono.empty();
            }

            // 先尝试从缓存中读取 body
            return Mono.defer(() -> {
                        Object cachedBody = exchange.getAttribute("cachedRequestBody");
                        if (cachedBody instanceof DataBuffer) {
                            DataBuffer buffer = (DataBuffer) cachedBody;

                            byte[] bytes = new byte[buffer.readableByteCount()];
                            buffer.read(bytes);

                            String body = new String(bytes, StandardCharsets.UTF_8);
                            log.info("Cached body used for token extraction: {}", body);

                            return Mono.just(body);
                        }
                        return Mono.empty();
                    })
                    .switchIfEmpty(Mono.defer(() -> {
                        log.warn("No cached body found, attempting to read raw body...");

                        // 如果没有缓存，则尝试直接读取原始 body（仅限第一次）
                        return DataBufferUtils.join(exchange.getRequest().getBody())
                                .map(dataBuffer -> {
                                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                                    dataBuffer.read(bytes);
                                    DataBufferUtils.release(dataBuffer);
                                    return bytes;
                                })
                                .map(bytes -> new String(bytes, StandardCharsets.UTF_8));
                    }))
                    .flatMap(body -> {
                        // 使用正则提取 token 字段内容
                        String tokenRegex = "name=\"token\"[\\r\\n]+(?:.*?\\r\\n)?(\\r\\n)([\\s\\S]*?)(?=\\r\\n--" + Pattern.quote(boundary) + ")";
                        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(tokenRegex);
                        java.util.regex.Matcher matcher = pattern.matcher(body);

                        if (matcher.find()) {
                            String token = matcher.group(2).trim();
                            log.info("Extracted token manually: {}", token);
                            return Mono.just(token);
                        }

                        return Mono.empty();
                    })
                    .filter(token -> token != null && !token.isEmpty())
                    .map(token -> {
                        if (token.startsWith("Part 'token=")) {
                            token = token.replace("Part 'token=", "").replaceAll("'", "");
                        }
                        return token;
                    })
                    .switchIfEmpty(Mono.defer(() -> {
                        log.error("token not found in manual parsing");
                        return Mono.empty();
                    }));
        }

        return Mono.empty(); // 不支持的类型
    }


    // 提取 boundary
    private Optional<String> getBoundary(MediaType mediaType) {
        String boundary = mediaType.getParameter("boundary");
        return Optional.ofNullable(boundary);
    }




//    private Mono<String> extractTokenFromFormData(ServerWebExchange exchange) {
//        HttpHeaders headers = exchange.getRequest().getHeaders();
//        MediaType contentType = headers.getContentType();
//
//        if (MediaType.APPLICATION_FORM_URLENCODED.isCompatibleWith(contentType)) {
//            // 提取 application/x-www-form-urlencoded 中的参数
//            return exchange.getFormData().flatMap(formData -> {
//                String token = formData.getFirst("token");
//                if (token == null) {
//                    return Mono.empty();
//                }
//                return Mono.justOrEmpty(token);
//            });
//        } else if (MediaType.MULTIPART_FORM_DATA.isCompatibleWith(contentType)) {
//            // 提取 multipart/form-data 中的参数
//            return exchange.getMultipartData().flatMap(multiValueMap -> {
//                if (!multiValueMap.containsKey("token")) {
//                    return Mono.empty();
//                }
//                String originToken = multiValueMap.getFirst("token").toString();
//                if (originToken.startsWith("Part 'token=")) {
//                    originToken = originToken.replaceAll("Part 'token=", "");
//                }
//                if (originToken.endsWith("'")) {
//                    originToken = originToken.replaceAll("'", "");
//                }
//                return Mono.justOrEmpty(originToken);
//            });
//        }
//
//        return Mono.empty(); // 如果不是支持的类型，返回 Mono.empty()
//    }
    
    private boolean checkPath(ServerWebExchange exchange) {
        // 校验需要拦截的路径和客户端类型
        String clientType = exchange.getRequest().getHeaders().getFirst("clientType");
        if (clientType != null) {
            clientType = clientType.toLowerCase();
        }
        String path = exchange.getRequest().getURI().getPath();
        boolean containsPath = notAuthUrlProperties.getOpenApiUri().contains(path.replace(B_ENTPOINT, ""));
        boolean containsClient = clientType != null && notAuthUrlProperties.getClientType().contains(clientType);
        return containsPath && !containsClient;
    }
    
    @Override
    public int getOrder() {
        return -10;
    }
    
    /**
     * 提取 Token：从请求头、查询参数或请求体中提取
     */
    private Mono<String> extractToken(ServerWebExchange exchange) {
        // 2. 尝试从查询参数中获取
        String tokenFromQueryParams = extractTokenFromQueryParams(exchange);
        if (StringUtil.isNotBlank(tokenFromQueryParams)) {
            return Mono.just(tokenFromQueryParams);
        }

        // 3. 尝试从请求体中获取（如果是 JSON）
        // return extractTokenFromBody(exchange);
        return Mono.empty();
    }
    
    private String extractTokenFromHeader(ServerWebExchange exchange) {
        return exchange.getRequest().getHeaders().getFirst("token");
    }
    
    private String extractTokenFromQueryParams(ServerWebExchange exchange) {
        String token = exchange.getRequest().getHeaders().getFirst("sharedToken");
        if (StringUtil.isNotBlank(token)) {
            return token;
        }
        return exchange.getRequest().getQueryParams().getFirst("token");
    }
    
//    private Mono<String> extractTokenFromBody(ServerWebExchange exchange) {
//        try {
//            if (MediaType.APPLICATION_JSON.isCompatibleWith(exchange.getRequest().getHeaders().getContentType())) {
//                // 检查请求体是否为空
//                if (exchange.getRequest().getHeaders().getContentLength() <= 0) {
//                    return Mono.empty(); // 请求体为空，返回 Mono.empty()
//                }
//
//                // 请求体是 JSON，从中提取 token
//                return DataBufferUtils.join(exchange.getRequest().getBody())
//                        .map(dataBuffer -> {
//                            byte[] bytes = new byte[dataBuffer.readableByteCount()];
//                            dataBuffer.read(bytes);
//                            DataBufferUtils.release(dataBuffer); // 释放资源
//                            return new String(bytes, StandardCharsets.UTF_8);
//                        })
//                        .flatMap(body -> {
//                            try {
//                                // 解析 JSON 并提取 "token" 字段
//                                JsonNode jsonNode = objectMapper.readTree(body);
//                                String token = jsonNode.path("token").asText(null);
//
//                                // 缓存请求体（供后续流程使用）
//                                cacheRequestBody(exchange, body);
//
//                                return Mono.justOrEmpty(token);
//                            } catch (Exception e) {
//                                return Mono.empty();
//                            }
//                        });
//            } else {
//                // return extractTokenFromFormData(exchange);
//                return Mono.empty();
//            }
//        } catch (Exception e) {
//            return Mono.empty();
//        }
//    }

    
    
    /**
     * 缓存请求体
     */
//    private void cacheRequestBody(ServerWebExchange exchange, String body) {
//        DataBuffer dataBuffer = exchange.getResponse().bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
//        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate().build();
//        exchange.mutate().request(mutatedRequest).build();
//    }
}
