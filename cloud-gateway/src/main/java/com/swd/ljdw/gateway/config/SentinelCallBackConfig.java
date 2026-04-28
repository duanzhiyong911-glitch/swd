//package com.swd.ljdw.gateway.config;
//
//import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.BlockRequestHandler;
//import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.GatewayCallbackManager;
//import com.alibaba.csp.sentinel.slots.block.authority.AuthorityException;
//import com.alibaba.csp.sentinel.slots.block.degrade.DegradeException;
//import com.alibaba.csp.sentinel.slots.block.flow.FlowException;
//import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowException;
//import com.alibaba.csp.sentinel.slots.system.SystemBlockException;
//import com.alibaba.fastjson.JSONObject;
//import com.swd.ljdw.commons.constant.ResponseCode;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.MediaType;
//import org.springframework.web.reactive.function.BodyInserters;
//import org.springframework.web.reactive.function.server.ServerResponse;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//import javax.annotation.PostConstruct;
//
///**
// * 配置限流后的输出信息
// */
//@Configuration
//public class SentinelCallBackConfig implements BlockRequestHandler {
//
//    @Override
//    public Mono<ServerResponse> handleRequest(ServerWebExchange serverWebExchange, Throwable e) {
//        String msg = null;
//        // TODO 翻译
//        if (e instanceof FlowException) {
//            msg = "限流了,请稍后访问";
//        } else if (e instanceof DegradeException) {
//            msg = "降级了，返回默认数据";
//        } else if (e instanceof ParamFlowException) {
//            msg = "热点参数限流";
//        } else if (e instanceof SystemBlockException) {
//            msg = "系统规则（负载/...不满足要求）";
//        } else if (e instanceof AuthorityException) {
//            msg = "授权规则不通过";
//        }
//
//        JSONObject jsonObject = new JSONObject();
//        jsonObject.put(ResponseCode.RET, ResponseCode.FAIL);
//        jsonObject.put(ResponseCode.MSG, msg);
//        jsonObject.put(ResponseCode.CODE, HttpStatus.TOO_MANY_REQUESTS);
//        jsonObject.put(ResponseCode.TIME, System.currentTimeMillis());
//
//        return ServerResponse.status(HttpStatus.TOO_MANY_REQUESTS)
//                .contentType(MediaType.APPLICATION_JSON)
//                .body(BodyInserters.fromObject(jsonObject));
//    }
//
//    @PostConstruct
//    public void initBlockRequestHandler() {
//        GatewayCallbackManager.setBlockHandler(this);
//    }
//
//}
