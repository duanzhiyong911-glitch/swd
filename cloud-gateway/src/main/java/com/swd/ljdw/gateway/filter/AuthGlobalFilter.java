package com.swd.ljdw.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.ClientTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.Env;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.JacksonUtils;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.gateway.constant.NotAuthUrlProperties;
import com.swd.ljdw.gateway.service.InternationalizationService;
import com.swd.ljdw.gateway.util.ExceptionUtils;
import com.swd.ljdw.gateway.util.JwtUtil;
import com.swd.ljdw.gateway.util.RedisUtils;
import com.swd.ljdw.gateway.util.ResponseUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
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
import org.springframework.util.MultiValueMap;
import org.springframework.util.PathMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * 将登录用户的JWT转化成用户信息的全局过滤器
 * @author ivanhuang
 */
@Component
@Slf4j
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    @Resource
    private NotAuthUrlProperties notAuthUrlProperties;
    @Resource
    private RedisUtils redisUtils;
    @Value("${spring.profiles.active}")
    private String environment;
    @Autowired
    private InternationalizationService internationalizationService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        //不需要认证的url，不过滤放行的url
        if(shouldSkip(exchange.getRequest().getURI().getPath())){
            return chain.filter(exchange);
        }
        //application/json
        ServerHttpResponse originalResponse = exchange.getResponse();
        String lang = exchange.getRequest().getHeaders().getFirst("Accept-Language");
        String path = exchange.getRequest().getURI().getPath();
        String clienttype = exchange.getRequest().getHeaders().getFirst("clienttype");
        String jwt = exchange.getRequest().getHeaders().getFirst("token");
        //用户分享生成的token只允许放在header中
        if(StringUtil.isBlank(jwt)){
            jwt = exchange.getRequest().getHeaders().getFirst("sharedToken");
        }
        // 如果 jwt 空，则直接返回
        if(StringUtils.isEmpty(jwt)){
            String responseBody = "{\"ret\": 0, \"code\": \"10000\", \"msg\": \"鉴权失败，无token或类型\", \"success\": false}";
            DataBuffer buffer = originalResponse.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8));
            originalResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
            originalResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
            return originalResponse.writeWith(Mono.just(buffer));
        }
        if (StringUtils.isNotBlank(path) &&
                path.endsWith(".do") &&
                ClientTypeConstant.getAppClientType().contains(clienttype) &&
                jwt.length() < 300){

            String responseBody = "{\"ret\": 0, \"code\": \"10004\", \"msg\": \"error=001 服务升级，如果无法登录请联系平台客服处理！\", \"success\": false, \"transCode\": \"91002\"}";
            String internationalize = internationalizationService.internationalize(responseBody, lang);
            DataBuffer buffer = originalResponse.bufferFactory().wrap(internationalize.getBytes(StandardCharsets.UTF_8));
            originalResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
            originalResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
            return originalResponse.writeWith(Mono.just(buffer));
        } else if (jwt.length() < 300){
            String responseBody = "{\"ret\": 0, \"code\": \"10001\", \"msg\": \"无效token，请重新登录\", \"success\": false}";
            DataBuffer buffer = originalResponse.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8));
            originalResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
            originalResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
            return originalResponse.writeWith(Mono.just(buffer));
        }

        try {
            Claims claims = JwtUtil.parseJWT(jwt);
            String userInfo = claims.getSubject();
            TokenUser user = UserContextHolder.parseTokenUserFromUserInfo(userInfo);
            //过期jwt，则直接返回
//            if(claims.getExpiration().compareTo(new Date()) < 0
//                    || isInvalidateToken(RedisConstant.SAAS_INVALIDATE_TOKEN_KEY+user.getUserId(),claims.getIssuedAt().getTime())){
            if(isInvalidateToken(RedisConstant.SAAS_INVALIDATE_TOKEN_KEY+user.getUserId(),claims.getIssuedAt().getTime())){
                log.error("token已过期。token=[{}]", jwt);
//                String responseBody = "{\"ret\": 0, \"code\": \"10002\", \"msg\": \"token已过期\", \"success\": false}";
//                DataBuffer buffer = originalResponse.bufferFactory().wrap("token已过期".getBytes(StandardCharsets.UTF_8));
//                originalResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
//                originalResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
//                return originalResponse.writeWith(Mono.just(buffer));
                return ResponseUtils.writeErrorUnAuth(originalResponse, "10002", "Token已过期");

            }
            // 拦截掉体验账号的url
            if (UserUtils.isExperienceAccount(user.getRoleId()) && doFilterUrl(exchange.getRequest().getURI().getPath())) {
//                String lang = exchange.getRequest().getHeaders().getFirst("Accept-Language");
                String responseBody = ExceptionUtils.getNormalExceptionString(originalResponse, lang, ErrorTranslateCode.DEMO_IS_NOT_SUPPORT_EDIT_FUNCTION);
                return originalResponse.writeWith(Mono.just(originalResponse.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8))));
            }

            // 更新语言
            if (StringUtils.isNotBlank(lang) && !lang.equals(user.getLang())){
                if (lang.equals("id") || lang.equals("in")){
                    lang = "yn";
                }
                if (lang.equals("ka")){
                    lang = "geo";
                }
                user.setLang(lang);
                userInfo = JacksonUtils.getBeanToJson(user);
            }

            //将 jwt 中解析用户信息并设置到Header中
            ServerHttpRequest request = exchange.getRequest().mutate()
                    .header("userInfo", URLEncoder.encode(userInfo,"UTF-8"))
                    .build();
            exchange = exchange.mutate().request(request).build();
        } catch (ExpiredJwtException e) {
            log.warn("token已过期,token=[{}]", jwt);
            return ResponseUtils.writeErrorUnAuth(originalResponse, "10002", "Token已过期");
        }catch (JwtException e) {
            // 其他所有 JWT 相关的异常
            log.warn("JWT parse error: {}", e.getMessage());
            return ResponseUtils.writeErrorUnAuth(originalResponse, "10003", "Token异常");
        } catch (Exception e){
            log.error("jwt parse or set userInfo to header failed" + e);
//            String responseBody = "{\"ret\": 0, \"code\": \"10003\", \"msg\": \"Token异常\", \"success\": false}";
//            DataBuffer buffer = originalResponse.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8));
//            originalResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
//            originalResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
//            return originalResponse.writeWith(Mono.just(buffer));
            return ResponseUtils.writeErrorUnAuth(originalResponse, "10003", "Token异常");

        }
        ServerWebExchange finalExchange = exchange;
        return chain.filter(exchange)
                //filter的后置处理
                .then(Mono.fromRunnable(() -> {
//                    ServerHttpResponse finalResponse = finalExchange.getResponse();
//                    ServerHttpRequest finalRequest = finalExchange.getRequest();
//                    //请求日志推送MQ
//                    String logDtoStr = finalRequest.getHeaders().getFirst("logDto");
//                    LogDto logDto = JacksonUtils.getJsonToBean(logDtoStr, LogDto.class);
//                    Date now = new Date();
//                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd  HH:mm:ss:SSS");
//                    sdf.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
//                    logDto.setResTime(sdf.format(now));
//                    logDto.setResCode(finalResponse.getStatusCode().value());
////                    logDto.setResSize(responseResult.getBytes().length);
//
//                    log.info(JacksonUtils.getBeanToJson(logDto));
                    //todo mq推送

                    //国际化
                }));
    }
    
    
    /**
     * 判断token是否失效
     *
     * @param key redis key
     * @param iatTime token 签发时间
     * @return true失效
     */
    public boolean isInvalidateToken(String key,long iatTime){
        if (!redisUtils.hasKey(key)){
            return false;
        }
        Object value = redisUtils.get(key);
        if (value instanceof String) {
            try {
                long storedTime = Long.parseLong((String) value);
                // 判断是否失效：操作时间大于签发时间
                return storedTime > iatTime;
            } catch (NumberFormatException e) {
                log.warn("redis存储的失效时间格式错误，key=" + key);
                return false;
            }
        } else {
            log.warn("redis存储的失效时间格式错误，key=" + key);
            return false;
        }
    }

    /**
     * 读取请求用户ip
     * @return
     */
    private String getIdAddress(ServerHttpRequest request) {
        HttpHeaders headers = request.getHeaders();
        String ip = headers.getFirst("x-forwarded-for");
        if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
            // 多次反向代理后会有多个ip值，第一个ip才是真实ip
            if (ip.indexOf(",") != -1) {
                ip = ip.split(",")[0];
            }
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = headers.getFirst("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = headers.getFirst("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = headers.getFirst("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = headers.getFirst("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = headers.getFirst("X-Real-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddress().getAddress().getHostAddress();
        }
        return ip.equals("0:0:0:0:0:0:0:1") ? "127.0.0.1" : ip;
    }

    /**
     * 无需过滤的路径
     */
    private boolean shouldSkip(String currentUrl) {
        if (StringUtils.isNotBlank(currentUrl)
                && currentUrl.contains("websocket")){
            return true;
        }
        PathMatcher pathMatcher = new AntPathMatcher();
        for (String skipPath : notAuthUrlProperties.getShouldSkipUrls()) {
            if (pathMatcher.match(skipPath, currentUrl)) {
                return true;
            }
        }
        // TODO需要修改为海外环境
        if (Boolean.TRUE.equals(notAuthUrlProperties.getTokenLengthFlag())||
                Env.getAllAbroadEnvs().contains(environment)){
            if (currentUrl.startsWith("/video")){
                return true;
            }
            if (!currentUrl.contains("alarm-service")&&
                    !currentUrl.contains("device-service")&&
                    !currentUrl.contains("function-package-service")&&
                    !currentUrl.contains("general-service")&&
                    !currentUrl.contains("location-service")&&
                    !currentUrl.contains("multimedia-service")&&
                    !currentUrl.contains("user-service")&&
                    !currentUrl.contains("pay-center")){
                return true;
            }
        }
        currentUrl = currentUrl.replaceAll("/openapi", "");
        currentUrl = currentUrl + ".do";
        return notAuthUrlProperties.getOpenApiUri().contains(currentUrl)||currentUrl.contains("websocket");
    }
    
    /**
     * 需要拦截的路径
     */
    private boolean doFilterUrl(String currentUrl) {
        PathMatcher pathMatcher = new AntPathMatcher();
        for (String skipPath : notAuthUrlProperties.getForbiddenDemoUserUrls()) {
            if (pathMatcher.match(skipPath, currentUrl)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否拥有此接口权限
     * @return
     */
//    private boolean existInterfacePerms(Claims claims, URI uri) {
//        TokenUser tokenUser = JacksonUtils.getJsonToBean(claims.getSubject(), TokenUser.class);
//        if(ObjectUtil.isNull(tokenUser)){
//            return false;
//        }
//        if(StringUtils.contains(tokenUser.getPerms(), uri.getPath())){
//            return true;
//        }else {
//            return false;
//        }
//    }

    @Override
    public int getOrder() {
        return 0;
    }

    @Bean
    public CorsWebFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("*");
        config.setAllowCredentials(true);
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        source.registerCorsConfiguration("/**", config);

        return new CorsWebFilter(source);
    }
    
}
