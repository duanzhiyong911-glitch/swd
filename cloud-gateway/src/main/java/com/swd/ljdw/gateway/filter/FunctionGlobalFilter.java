//package com.swd.ljdw.gateway.filter;
//
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import com.swd.ljdw.commons.util.UserUtils;
//import com.swd.ljdw.gateway.constant.SaasConstant;
//import com.swd.ljdw.gateway.entity.TokenUser;
//import com.swd.ljdw.gateway.entity.dto.FunctionDto;
//import com.swd.ljdw.gateway.service.FunctionService;
//import com.swd.ljdw.gateway.util.JwtUtil;
//import com.swd.ljdw.gateway.util.RedisUtils;
//import io.jsonwebtoken.Claims;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections4.CollectionUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.cloud.gateway.filter.GatewayFilterChain;
//import org.springframework.cloud.gateway.filter.GlobalFilter;
//import org.springframework.core.Ordered;
//import org.springframework.core.io.buffer.DataBuffer;
//import org.springframework.core.io.buffer.DataBufferFactory;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.server.reactive.ServerHttpResponse;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//import java.nio.charset.StandardCharsets;
//import java.util.List;
//import java.util.stream.Collectors;
//
///**
// * @author LSY
// * @since 2023/12/15
// */
//@Slf4j
//@Component
//public class FunctionGlobalFilter implements GlobalFilter, Ordered {
//    @Autowired
//    private RedisUtils redisUtils;
//    @Autowired
//    private FunctionService functionService;
//
////    private static Mono<Void> configError(ServerWebExchange exchange) {
////        ServerHttpResponse response = exchange.getResponse();
////        DataBuffer buffer = response.bufferFactory().wrap("系统配置缺失".getBytes(StandardCharsets.UTF_8));
////        response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
////        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, "text/json;charset=UTF-8");
////        return response.writeWith(Mono.just(buffer));
////    }
//
//
//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
//        String jwt = exchange.getRequest().getHeaders().getFirst("token");
//        try {
//            if (StringUtils.isNotEmpty(jwt)) {
//                Claims claims = JwtUtil.parseJWT(jwt);
//                TokenUser tokenUser = JSONObject.parseObject(claims.getSubject(), TokenUser.class);
//                //B端才进行校验
//                if (tokenUser.getUserType() == SaasConstant.USER_TYPE_TOB) {
//                    String url = exchange.getRequest().getURI().getPath();
//                    List<FunctionDto> functions = functionService.getFunctionConfig(url);
//                    if (CollectionUtils.isNotEmpty(functions)) {
//                        log.info("FunctionGlobalFilter filter url:{}, functions:{}", url, JSON.toJSONString(functions));
//                        boolean hasRight = true;
//                        List<String> configFunctionIds = functions.stream().map(fun->String.valueOf(fun.getFuncId())).collect(Collectors.toList());
//                        if (functions.get(0).getRule() == SaasConstant.FUN_RULE_DEVICE) {
//                            // todo
////                            String carId = exchange.getRequest().getHeaders().getFirst("carId");
////                            hasRight = functionService.checkRightsByDevice(carId, functions.get(0).getFuncId());
//                        } else if (functions.get(0).getRule() == SaasConstant.FUN_RULE_USER) {
//                            hasRight = functionService.checkRightsByUser(tokenUser, configFunctionIds);
//                        }
//                        if (!hasRight) {
//                            return functionFail(exchange);
//                        }
//                    }
//                }
//                com.swd.ljdw.commons.pojo.TokenUser commonTokenUser = JSONObject.parseObject(claims.getSubject(), com.swd.ljdw.commons.pojo.TokenUser.class);
//                // 单设备用户
//                if (UserUtils.singleDevice(commonTokenUser)){
//                    String url = exchange.getRequest().getURI().getPath();
//                    List<FunctionDto> functions = functionService.getFunctionConfig(url);
//                    if (CollectionUtils.isNotEmpty(functions)) {
//                        boolean hasRight = true;
//                        List<String> configFunctionIds = functions.stream().map(fun->String.valueOf(fun.getFuncId())).collect(Collectors.toList());
//                        hasRight = functionService.checkRightsBySingleDevice(commonTokenUser, configFunctionIds);
//                        if (!hasRight) {
//                            return functionFail(exchange);
//                        }
//                    }
//                }
//            }
//        } catch (Exception e) {
//            log.error("function filter failed:" + e);
//            return functionFail(exchange);
//        }
//
//
////        String funcCode = functionUrlProperties.getFuncCode(url);
////        if (StringUtils.isBlank(funcCode)) {
////            log.debug("已跳过功能权限校验, url[{}]", url);
////            return chain.filter(exchange);
////        }
////
////        String carId = exchange.getRequest().getHeaders().getFirst("carId");
////        if (StringUtils.isBlank(carId)) {
////            log.warn("功能权限校验缺失设备id, url[{}]", url);
////            return fail(exchange);
////        }
////
////        String code = redisUtils.hget(RedisConstant.FUNC_CODE, funcCode);
////        if (StringUtils.isBlank(code)) {
////            log.error("功能权限配置错误，无法找到功能编码[{}]的redis缓存, url[{}]", funcCode, url);
////            return configError(exchange);
////        }
////
////        if (!redisUtils.isMember(RedisConstant.getCarFuncKey(carId), code)) {
////            log.debug("功能权限缺失, 设备id[{}], 功能编码[{}], url[{}]", carId, funcCode, url);
////            return fail(exchange);
////        }
//
//        return chain.filter(exchange);
//    }
//
//    private static Mono<Void> functionFail(ServerWebExchange exchange) {
////        ServerHttpResponse response = exchange.getResponse();
////        DataBuffer buffer = response.bufferFactory().wrap("缺失设备id/功能权限".getBytes(StandardCharsets.UTF_8));
////        response.setStatusCode(HttpStatus.FORBIDDEN);
////        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, "text/json;charset=UTF-8");
////        return response.writeWith(Mono.just(buffer));
//        // 创建一个包含code、msg、data的JSON字符串
//        String responseBody = "{\"ret\": 0, \"code\": \"403\", \"msg\": \"版本校验不通过\", \"success\": false}";
//        // 获取DataBufferFactory（用于创建DataBuffer）
//        DataBufferFactory bufferFactory = exchange.getResponse().bufferFactory();
//        // 将JSON字符串转换为DataBuffer
//        DataBuffer dataBuffer = bufferFactory.wrap(responseBody.getBytes(StandardCharsets.UTF_8));
//        exchange.getResponse().getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json;charset=UTF-8");
//        // 设置响应状态码（如果需要）
//        exchange.getResponse().setStatusCode(HttpStatus.OK);
//        // 设置响应体
//        return exchange.getResponse().writeWith(Mono.just(dataBuffer));
//    }
//
//    @Override
//    public int getOrder() {
//        return 3;
//    }
//
//
//}
