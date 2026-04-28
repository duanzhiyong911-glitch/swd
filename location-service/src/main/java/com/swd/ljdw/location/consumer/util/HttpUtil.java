package com.swd.ljdw.location.consumer.util;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.ResponseHandler;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.EntityBuilder;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.util.EntityUtils;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.TimeUnit;


/**
 * http请求工具类
 *
 * @date 2016年9月22日
 */
@Slf4j
public class HttpUtil {
    public static final HttpClient HTTP_CLIENT = getHttpClient();

    private static final int MAX_CONNECT_TOTAL = 100;
    private static final int DEFAULT_MAX_CONNECT_PER_ROUTE = 10;
    private static final int DEFAULT_CONNECT_TIMEOUT = 1000;
    private static final int DEFAULT_CONNECTION_REQUEST_TIMEOUT = 2 * 1000;
    private static final int DEFAULT_SOCKET_TIMEOUT = 3 * 1000;
    private static final int IDLE_TIME = 5 * 1000;

    private static HttpClient getHttpClient() {
        PoolingHttpClientConnectionManager connectionManager = getHttpClientConnectionManager();
        RequestConfig requestConfig = getRequestConfig();
        return HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .evictIdleConnections(IDLE_TIME, TimeUnit.MILLISECONDS)
                .build();
    }

    private static PoolingHttpClientConnectionManager getHttpClientConnectionManager() {
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        // 连接池连接最大数量
        connectionManager.setMaxTotal(MAX_CONNECT_TOTAL);
        // 默认各域名连接最大数量
        connectionManager.setDefaultMaxPerRoute(DEFAULT_MAX_CONNECT_PER_ROUTE);
        return connectionManager;
    }

    private static RequestConfig getRequestConfig() {
        return RequestConfig.custom()
                // 设置建立连接的超时时间
                .setConnectTimeout(DEFAULT_CONNECT_TIMEOUT)
                // 从连接池中拿连接的等待超时时间
                .setConnectionRequestTimeout(DEFAULT_CONNECTION_REQUEST_TIMEOUT)
                // 发出请求后等待对端应答的超时时间
                .setSocketTimeout(DEFAULT_SOCKET_TIMEOUT)
                .build();
    }

    public static <T,R> R postJson(String url, T param, Class<R> respClass) {
        HttpPost httpPost = new HttpPost(url);
        String paramStr = null;
        if (Objects.nonNull(param)) {
            paramStr = JSON.toJSONString(param);
            HttpEntity httpEntity = EntityBuilder.create()
                    .setText(paramStr)
                    .setContentEncoding(StandardCharsets.UTF_8.name())
                    .build();
            httpPost.setEntity(httpEntity);
        }
        R resp = null;
        try {
            resp = HTTP_CLIENT.execute(httpPost, getResponseHandler(respClass));
            log.info("http请求成功 url={}, param={}, 返回={}", url, paramStr, JSON.toJSONString(resp));
        } catch (Exception e) {
            log.error("http请求失败 url={}, param={}, 返回={}", url, paramStr, JSON.toJSONString(resp), e);
        }
        return resp;
    }

    private static <R> ResponseHandler<R> getResponseHandler(Class<R> respClass) {
        return response -> {
            int statusCode = response.getStatusLine().getStatusCode();
            if (HttpStatus.SC_OK != statusCode) {
                throw new ClientProtocolException("http状态码:" + statusCode);
            }
            HttpEntity entity = response.getEntity();
            return Objects.isNull(entity) ? null : JSON.parseObject(EntityUtils.toString(entity, StandardCharsets.UTF_8), respClass);
        };
    }

}