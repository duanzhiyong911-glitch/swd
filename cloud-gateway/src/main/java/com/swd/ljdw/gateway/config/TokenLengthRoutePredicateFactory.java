package com.swd.ljdw.gateway.config;

import org.apache.commons.lang3.StringUtils;
import org.springframework.cloud.gateway.handler.predicate.AbstractRoutePredicateFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.util.function.Predicate;

@Component
public class TokenLengthRoutePredicateFactory extends AbstractRoutePredicateFactory<TokenLengthRoutePredicateFactory.Config> {

    public TokenLengthRoutePredicateFactory() {
        super(Config.class);
    }

    @Override
    public Predicate<ServerWebExchange> apply(Config config) {
        return exchange -> {

            String token = exchange.getRequest().getHeaders().getFirst("sharedToken");
            if (StringUtils.isBlank(token)){
                token = exchange.getRequest().getHeaders().getFirst("token");
            }
            if (StringUtils.isBlank(token)) {
                token = exchange.getRequest().getQueryParams().getFirst("token");
            }
            if (token != null) {
                int tokenLength = token.length();
                String path = exchange.getRequest().getURI().getPath();
                return config.getOperator().equals("gt") && tokenLength > config.getLength()
                        || config.getOperator().equals("le") && tokenLength <= config.getLength();
//                if (tokenLength > 300) {
//                    exchange.getAttributes().put("service", "general-service");
//                } else if (path.startsWith("/video")) {
//                    exchange.getAttributes().put("service", "springboot-video");
//                } else {
//                    exchange.getAttributes().put("service", "ljdw-web");
//                }
            }
            return true;
        };
    }

    public static class Config {
        private String headerName = "token"; // 默认Header名称
        private String operator; // 运算符：gt（大于）、le（小于等于）
        private int length; // 比较的长度

        // Getter和Setter
        public String getHeaderName() { return headerName; }
        public void setHeaderName(String headerName) { this.headerName = headerName; }
        public String getOperator() { return operator; }
        public void setOperator(String operator) { this.operator = operator; }
        public int getLength() { return length; }
        public void setLength(int length) { this.length = length; }
    }
}
