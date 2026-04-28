package com.swd.ljdw.location.util;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.ResponseHandler;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.EntityBuilder;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.ContentType;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.util.EntityUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * HttpClient工具类
 * @author Leon
 * 2016-6-22 04:00:20
 */
@Slf4j
public class HttpClientUtil {

	public static final PrivateKey RSA_PK = getRSAPrivatekey();
	public static final HttpClient HTTP_CLIENT = getHttpClient();

	public static final String RSA_PKCS8_PRIVATE_DER_FILE = "rsa_pkcs8_private.der";
	private static final String RSA = "RSA";
	private static final String SHA256_WITH_RSA = "SHA256WithRSA";
	private static final String X_SHA256_WITH_RSA = "X-SHA256-With-RSA";

	private static final int MAX_CONNECT_TOTAL = 100;
	private static final int DEFAULT_MAX_CONNECT_PER_ROUTE = 10;
	private static final int DEFAULT_CONNECT_TIMEOUT = 1000;
	private static final int DEFAULT_CONNECTION_REQUEST_TIMEOUT = 2 * 1000;
	private static final int DEFAULT_SOCKET_TIMEOUT = 3 * 1000;

	@SuppressWarnings("AlibabaLowerCamelCaseVariableNaming")
	private static PrivateKey getRSAPrivatekey() {
		InputStream resourceAsStream = HttpClientUtil.class.getClassLoader().getResourceAsStream(RSA_PKCS8_PRIVATE_DER_FILE);
		if (Objects.isNull(resourceAsStream)) {
			log.error("获取RSA私钥文件失败");
			return null;
		}
		try {
			KeyFactory instance = KeyFactory.getInstance(RSA);
			byte[] privateKeyByteArr = StreamUtils.copyToByteArray(resourceAsStream);
			PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(privateKeyByteArr);
			return instance.generatePrivate(privateKeySpec);
		} catch (NoSuchAlgorithmException | InvalidKeySpecException | IOException e) {
			log.error("获取RSA私钥失败", e);
		}
		return null;
	}

	private static HttpClient getHttpClient() {
		PoolingHttpClientConnectionManager connectionManager = getHttpClientConnectionManager();
		RequestConfig requestConfig = getRequestConfig();
		return HttpClients.custom()
				.setConnectionManager(connectionManager)
				.setDefaultRequestConfig(requestConfig)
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

	public static <R> R getJson(String url, Map<String, String> param, Class<R> respClass) {
		URI uri;
		R resp = null;
		try {
			URIBuilder uriBuilder = new URIBuilder(url);
			if (!CollectionUtils.isEmpty(param)) {
				param.forEach(uriBuilder::addParameter);
			}
			uri = uriBuilder.build();
		} catch (URISyntaxException e) {
			log.error("参数处理失败,url:{},param:{}", url, JSON.toJSONString(param), e);
			return null;
		}

		HttpGet httpGet = new HttpGet(uri);
		try {
			resp = HTTP_CLIENT.execute(httpGet, getResponseHandler(respClass));
			log.info("http请求成功 url:{},param:{}, 返回={}", url, JSON.toJSONString(param), JSON.toJSONString(resp));
		} catch (Exception e) {
			log.error("http请求失败 url:{},param:{}, 返回={}", url, JSON.toJSONString(param), JSON.toJSONString(resp), e);
		}
		return resp;
	}

	public static <T,R> R postJsonWithSign(String url, T param, Class<R> respClass) {
		return postJsonWithSign(url, param, respClass, null);
	}

	public static <T,R> R postJsonWithSign(String url, T param, Class<R> respClass, List<Header> headerList) {
		return postJson(url, param, respClass, true, headerList);
	}

	public static <T,R> R postJson(String url, T param, Class<R> respClass) {
		return postJson(url, param, respClass, false, null);
	}

	private static <T,R> R postJson(String url, T param, Class<R> respClass, boolean needSign, List<Header> headerList) {
		HttpPost httpPost = new HttpPost(url);
		String paramStr = null;
		if (Objects.nonNull(param)) {
			paramStr = JSON.toJSONString(param);
			HttpEntity httpEntity = EntityBuilder.create()
					.setText(paramStr)
					.setContentType(ContentType.APPLICATION_JSON)
					.setContentEncoding(StandardCharsets.UTF_8.name())
					.build();
			httpPost.setEntity(httpEntity);
		}
		String sign = null;
		if (needSign) {
			sign = sign(url, paramStr);
			if (Objects.isNull(sign)) {
				return null;
			}
			httpPost.addHeader(X_SHA256_WITH_RSA, sign);
		}
		if (!CollectionUtils.isEmpty(headerList)) {
			headerList.forEach(httpPost::addHeader);
		}
		R resp = null;
		try {
			resp = HTTP_CLIENT.execute(httpPost, getResponseHandler(respClass));
			log.info("http请求成功 url={}, param={}, sign = {}, 返回={}", url, paramStr, sign, JSON.toJSONString(resp));
		} catch (Exception e) {
			log.error("http请求失败 url={}, param={} sign = {}, 返回={}", url, paramStr, sign, JSON.toJSONString(resp), e);
		}
		return resp;
	}

	private static String sign(String url, String paramStr) {
		try {
			Signature sha256WithRSA = Signature.getInstance(SHA256_WITH_RSA);
			sha256WithRSA.initSign(RSA_PK);
			sha256WithRSA.update(Objects.isNull(paramStr) ? new byte[0] : paramStr.getBytes(StandardCharsets.UTF_8));
			byte[] sign = sha256WithRSA.sign();
			return Base64.getEncoder().encodeToString(sign);
		} catch (NoSuchAlgorithmException | InvalidKeyException | SignatureException e) {
			log.error("签名失败 url={}, param={}", url, paramStr, e);
		}
		return null;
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
