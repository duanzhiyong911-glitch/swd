package com.swd.ljdw.gateway.filter;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.gateway.constant.MenuBusinessEnum;
import com.swd.ljdw.gateway.constant.RedisConstant;
import com.swd.ljdw.gateway.constant.RoleMenuUrlProperties;
import com.swd.ljdw.gateway.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * @author zcone
 */
@Slf4j
@Component
public class RoleMenuGlobalFilter implements GlobalFilter, Ordered {

    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private RoleMenuUrlProperties roleMenuUrlProperties;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String url = exchange.getRequest().getURI().getPath();
        String menuPerms = roleMenuUrlProperties.getRoleMenuPerms(url);
        if (StrUtil.isBlank(menuPerms)) {
            log.debug("已跳过角色权限校验, url[{}]", url);
            return chain.filter(exchange);
        }

        String roleId = exchange.getRequest().getHeaders().getFirst("roleId");
        if (StrUtil.isBlank(roleId)) {
            log.warn("角色权限校验缺失角色id, url[{}]", url);
            return fail(exchange);
        }
        String clientType = exchange.getRequest().getHeaders().getFirst("clientType");
        if (StrUtil.isBlank(clientType)) {
            log.warn("角色权限校验缺失客户端类型, url[{}]", url);
            return fail(exchange);
        }

        String code = redisUtils.hget(RedisConstant.MENU_PERMS, menuPerms);
        if (StrUtil.isBlank(code)) {
            log.error("角色权限配置错误，无法找到菜单编码[{}]的redis缓存, url[{}]", menuPerms, url);
            return configError(exchange);
        }
        // TODO 暂不支持C端
        Integer buzType = 1;
        Integer menuBusiness = MenuBusinessEnum.getMenuBusiness(clientType, buzType);
        if (Objects.isNull(menuBusiness)) {
            log.warn("角色权限校验缺失菜单业务类型, url[{}]", url);
            return fail(exchange);
        }
        if (!redisUtils.isMember(RedisConstant.getRoleMenuKey(roleId, menuBusiness), code)) {
            log.debug("角色权限缺失，角色id[{}]，客户端类型clientType[{}]，菜单编码[{}]，url[{}]", roleId, clientType, menuPerms, url);
            return fail(exchange);
        }

        return chain.filter(exchange);
    }

    private static Mono<Void> configError(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        DataBuffer buffer = response.bufferFactory().wrap("系统配置缺失".getBytes(StandardCharsets.UTF_8));
        response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, "text/json;charset=UTF-8");
        return response.writeWith(Mono.just(buffer));
    }

    private static Mono<Void> fail(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        DataBuffer buffer = response.bufferFactory().wrap("缺失角色id/客户端类型/菜单权限".getBytes(StandardCharsets.UTF_8));
        response.setStatusCode(HttpStatus.FORBIDDEN);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, "text/json;charset=UTF-8");
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return 2;
    }

}
