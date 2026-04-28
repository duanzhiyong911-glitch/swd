package com.swd.ljdw.gateway.filter;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphO;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRuleManager;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayFlowRule;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayRuleManager;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.client.config.NacosConfigService;
import com.google.common.collect.Maps;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.NormalizeTransUtil;
import com.swd.ljdw.gateway.constant.NotAuthUrlProperties;
import com.swd.ljdw.gateway.entity.SentinelGlobalFlowRule;
import com.swd.ljdw.gateway.service.InternationalizationService;
import com.swd.ljdw.gateway.util.EhcacheUtils;
import com.swd.ljdw.gateway.util.JwtUtil;
import com.swd.ljdw.gateway.util.RedisUtils;
import com.swd.ljdw.gateway.util.ResponseUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static cn.hutool.poi.excel.sax.AttributeName.s;

/**
 * @Description: 网关自定义限流规则
 * @Author: liduchang
 * @Date: 2025/10/09
 */
@Component
@Slf4j
public class SentinelGlobalFilter implements GlobalFilter, Ordered {

    // call:user:{ent_id}:interface:{date} 日调用量统计
    private static final long SENTINEL_CALL_TOTAL_EXPIRED = 3*24*60*60;

    private static final String USER_INTERFACE_RESOURCE_PREFIX = "user_interface_";
    private static final String USER_TOTAL_RESOURCE_PREFIX = "user_total_";
    private static final String USER_TOTAL_RESOURCE_DEFAULT = "user_total_default";

    private static final String DATA_ID = "cloud-gateway-flow-rules";
    private static final String GROUP = "SENTINEL_GROUP";


    @Resource
    private NotAuthUrlProperties notAuthUrlProperties;
    @Resource
    private RedisUtils redisUtils;
    @Autowired
    private InternationalizationService internationalizationService;
    @Autowired
    private NacosConfigService nacosConfigService;
    @Value("${day-req-limit.enable}")
    private boolean dayReqLimitEnable;
    @Autowired
    private ThreadPoolTaskExecutor openapiThreadPool;
    @Autowired
    private EhcacheUtils ehcacheUtils;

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
        String jwt = exchange.getRequest().getHeaders().getFirst("token");
        String clienttype = exchange.getRequest().getHeaders().getFirst("clienttype");
        //用户分享生成的token只允许放在header中
        if(StringUtil.isBlank(jwt)){
            jwt = exchange.getRequest().getHeaders().getFirst("sharedToken");
        }
        // 如果 jwt 空，则直接返回
        if(StringUtils.isEmpty(jwt)){
            String responseBody = "{\"ret\": 0, \"code\": \"10000\", \"msg\": \"鉴权失败，无token或类型\", \"success\": false}";
            String internationalize = internationalizationService.internationalize(responseBody, lang);
            DataBuffer buffer = originalResponse.bufferFactory().wrap(internationalize.getBytes(StandardCharsets.UTF_8));
            originalResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
            originalResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
            return originalResponse.writeWith(Mono.just(buffer));
        }
        // 旧B端的接口 && saas的web和app接口不做限流处理，只是针对sass的openapi接口做限流处理
        if (jwt.length() < 300){
             return chain.filter(exchange);
        }
        if (StringUtils.isNotBlank(clienttype)){
            return chain.filter(exchange);
        }
        TokenUser user = null;
        try {
            Claims claims = JwtUtil.parseJWT(jwt);
            String userInfo = claims.getSubject();
            user = UserContextHolder.parseTokenUserFromUserInfo(userInfo);
            //过期jwt，则直接返回
//            if(claims.getExpiration().compareTo(new Date()) < 0
//                    || isInvalidateToken(RedisConstant.SAAS_INVALIDATE_TOKEN_KEY+user.getUserId(),claims.getIssuedAt().getTime())){
            if(isInvalidateToken(RedisConstant.SAAS_INVALIDATE_TOKEN_KEY+user.getUserId(),claims.getIssuedAt().getTime())){
                log.warn("token已过期。token=[{}]", jwt);
//                DataBuffer buffer = originalResponse.bufferFactory().wrap("token已过期".getBytes(StandardCharsets.UTF_8));
//                originalResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
//                originalResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
//                return originalResponse.writeWith(Mono.just(buffer));
                return ResponseUtils.writeErrorUnAuth(originalResponse, "10002", "Token已过期");
            }
        }catch (ExpiredJwtException e) {
            log.warn("token已过期,token=[{}]", jwt);
            return ResponseUtils.writeErrorUnAuth(originalResponse, "10002", "Token已过期");
        }catch (JwtException e) {
            // 其他所有 JWT 相关的异常
            log.warn("JWT parse error: {}", e.getMessage());
            return ResponseUtils.writeErrorUnAuth(originalResponse, "10003", "Token异常");
        } catch (Exception e){
            log.error("jwt parse or set userInfo to header failed" + e);
//            String responseBody = "{\"ret\": 0, \"code\": \"10003\", \"msg\": \"Token异常\", \"success\": false}";
//            String internationalize = internationalizationService.internationalize(responseBody, lang);
//            DataBuffer buffer = originalResponse.bufferFactory().wrap(internationalize.getBytes(StandardCharsets.UTF_8));
//            originalResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
//            originalResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
//            return originalResponse.writeWith(Mono.just(buffer));
            return ResponseUtils.writeErrorUnAuth(originalResponse, "10003", "Token异常");

        }

        // 三级限流检查
        Entry interfaceEntry = null;
        Entry totalEntry = null;
        Entry defaultEntry = null;
        // 构造用户接口资源名
        String userInterfaceResource = USER_INTERFACE_RESOURCE_PREFIX + user.getEntId() + "_" + path;
        // 构造用户总体资源名
        String userTotalResource = USER_TOTAL_RESOURCE_PREFIX + user.getEntId();
        List<String> limitedResources = Lists.newArrayList();
        try {
            // 第一级：检查并应用接口级限流规则（如果配置了的话） qps限制
            if (existsFlowRule(userInterfaceResource, limitedResources)) {
                interfaceEntry = SphU.entry(userInterfaceResource);
            } else if (existsFlowRule(userTotalResource, limitedResources)) {
                // 第二级：检查并应用用户级限流规则（如果配置了的话）
                totalEntry = SphU.entry(userTotalResource);
            } else if (existsFlowRule(USER_TOTAL_RESOURCE_DEFAULT, limitedResources)) {
                // 第三级：检查并应用默认限流规则（如果配置了的话）
                defaultEntry = SphU.entry(USER_TOTAL_RESOURCE_DEFAULT);
            }
            // 日总额限制
            if (dayReqLimitEnable && dayReqLimit(userTotalResource, user.getEntId())){
                log.warn("用户接口请求被日总额限流，用户ID: {}，接口路径: {}，资源名称: {}", user.getEntId(), path, JSON.toJSONString(limitedResources));
                String sentinelLimitToast = getSentinelLimitToast(lang);
                DataBuffer buffer = originalResponse.bufferFactory().wrap(sentinelLimitToast.getBytes(StandardCharsets.UTF_8));
                originalResponse.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                originalResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
                return originalResponse.writeWith(Mono.just(buffer));
            }
            return chain.filter(exchange);
        } catch (BlockException e) {
            log.warn("用户接口请求被限流，用户ID: {}，接口路径: {}，资源名称: {}", user.getEntId(), path, JSON.toJSONString(limitedResources));
            String sentinelLimitToast = getSentinelLimitToast(lang);
            DataBuffer buffer = originalResponse.bufferFactory().wrap(sentinelLimitToast.getBytes(StandardCharsets.UTF_8));
            originalResponse.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            originalResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
            return originalResponse.writeWith(Mono.just(buffer));
        } finally {
            if (interfaceEntry != null) {
                interfaceEntry.exit();
            }
            if (totalEntry != null) {
                totalEntry.exit();
            }
            if (defaultEntry != null) {
                defaultEntry.exit();
            }
        }
    }

    /**
     * 检查是否存在指定资源的流控规则（包括普通规则和网关规则）
     * @param resourceName 资源名称
     * @return 是否存在规则
     */
    private boolean existsFlowRule(String resourceName, List<String> limitedResources) {
        // 检查普通流控规则
        List<FlowRule> flowRules = FlowRuleManager.getRules();
        boolean exists = flowRules.stream().anyMatch(rule -> resourceName.equals(rule.getResource()));
        if (exists) {
            limitedResources.add(resourceName);
            return true;
        }
        // 检查网关流控规则
        Collection<GatewayFlowRule> gatewayFlowRules = GatewayRuleManager.getRules();
        exists = gatewayFlowRules.stream().anyMatch(rule -> resourceName.equals(rule.getResource()));
        if (exists) {
            limitedResources.add(resourceName);
            return true;
        }
        // 检查热点参数规则
        Collection<ParamFlowRule> paramFlowRules = ParamFlowRuleManager.getRules();
        exists = paramFlowRules.stream().anyMatch(rule -> resourceName.equals(rule.getResource()));
        if (exists) {
            limitedResources.add(resourceName);
            return true;
        }
        return false;
    }

    private boolean dayReqLimit(String resourceName, Long entId) {
        try {
            String defaultGroup = getNacosConfig();
            if (StringUtils.isNotBlank(defaultGroup)){
                List<SentinelGlobalFlowRule> sentinelGlobalFlowRules = JSON.parseArray(defaultGroup, SentinelGlobalFlowRule.class);
                SentinelGlobalFlowRule flowRule = sentinelGlobalFlowRules.stream()
                        .filter(sentinelGlobalFlowRule -> resourceName.equals(sentinelGlobalFlowRule.getResource()))
                        .findFirst().orElse(null);

                long index = entId % RedisConstant.SENTINEL_CALL_TOTAL_NUM;
                String sentinelCallTotalListKey = String.format(RedisConstant.SENTINEL_CALL_TOTAL_LIST, index);
                String sentinelCallTotalKey = String.format(RedisConstant.SENTINEL_CALL_TOTAL, entId, DateTimeUtil.getNowTimeFormat(DateTimeUtil.YMD_FORMAT));
                String userTotalCall = redisUtils.get(sentinelCallTotalKey);
                if (Objects.nonNull(flowRule)
                        && Objects.nonNull(flowRule.getDayReqLimit())
                        && flowRule.getDayReqLimit() > 0){

                    if (StringUtils.isNotBlank(userTotalCall)){
                        long count = Long.parseLong(userTotalCall);
                        init(sentinelCallTotalKey, sentinelCallTotalListKey);
                        return count >= flowRule.getDayReqLimit();
                    } else {
                        incr(sentinelCallTotalKey, sentinelCallTotalListKey);
                    }
                } else {
                    if (StringUtils.isNotBlank(userTotalCall)){
                        init(sentinelCallTotalKey, sentinelCallTotalListKey);
                    } else {
                        incr(sentinelCallTotalKey, sentinelCallTotalListKey);
                    }
                    return false;
                }
            }
        } catch (NacosException e) {
            log.warn("dayReqLimit error resourceName：【{}】，entId：【{}】", resourceName, entId, e);
        }
        return false;
    }

    private String getNacosConfig() throws NacosException {
        String key = ehcacheUtils.getNaocsEcacheKey(DATA_ID, GROUP);
        Object o = ehcacheUtils.get(key, EhcacheUtils.NacosSentinelCacheName);
        if (Objects.nonNull(o)){
            return  (String) o;
        }
        String defaultGroup = nacosConfigService.getConfig(DATA_ID, GROUP, 1000);
        if (StringUtils.isNotBlank(defaultGroup)){
            ehcacheUtils.put(key, defaultGroup, EhcacheUtils.NacosSentinelCacheName);
        }
        return defaultGroup;
    }

    /**
     * 初始化日请求次数
     * @param sentinelCallTotalKey
     * @param sentinelCallTotalListKey
     */
    private void init(String sentinelCallTotalKey, String sentinelCallTotalListKey) {
        openapiThreadPool.submit(()->{
            redisUtils.incr(sentinelCallTotalKey, 1);
            redisUtils.zSet(sentinelCallTotalListKey, sentinelCallTotalKey);
        });
    }

    /**
     * 增加日请求次数
     * @param sentinelCallTotalKey
     * @param sentinelCallTotalListKey
     */
    private void incr(String sentinelCallTotalKey, String sentinelCallTotalListKey) {
        openapiThreadPool.submit(()->{
            redisUtils.set(sentinelCallTotalKey, "1", SENTINEL_CALL_TOTAL_EXPIRED);
            redisUtils.zSet(sentinelCallTotalListKey, sentinelCallTotalKey);
        });
    }


    private String getSentinelLimitToast(String lang){
        String responseBody = "{\"ret\": 0, \"code\": \"10005\", \"transCode\": \"10259\", \"msg\": \"请求过于频繁，请稍后重试\", \"success\": false}";
        return internationalizationService.internationalize(responseBody, lang);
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
     * 无需限流的接口，没有token的接口做不了限流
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
        return false;
    }

    @Override
    public int getOrder() {
        // 确保在SentinelGatewayFilter之后执行
        return 1;
    }


}