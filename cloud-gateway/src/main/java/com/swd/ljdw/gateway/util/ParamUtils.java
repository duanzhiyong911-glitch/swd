package com.swd.ljdw.gateway.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.core.ResolvableType;
import org.springframework.core.codec.Hints;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.MediaType;
import org.springframework.http.codec.HttpMessageReader;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.http.codec.multipart.FormFieldPart;
import org.springframework.http.codec.multipart.Part;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * @author LSY
 * @since 2025/10/9
 */
public class ParamUtils {

    private static final ResolvableType FORM_DATA_TYPE =
            ResolvableType.forClassWithGenerics(MultiValueMap.class, String.class, String.class);

    private static final ResolvableType MULTIPART_DATA_TYPE = ResolvableType.forClassWithGenerics(
            MultiValueMap.class, String.class, Part.class);

    private static final Mono<MultiValueMap<String, String>> EMPTY_FORM_DATA =
            Mono.just(CollectionUtils.unmodifiableMultiValueMap(new LinkedMultiValueMap<String, String>(0)))
                    .cache();

    private static final Mono<MultiValueMap<String, Part>> EMPTY_MULTIPART_DATA =
            Mono.just(CollectionUtils.unmodifiableMultiValueMap(new LinkedMultiValueMap<String, Part>(0)))
                    .cache();

    public static Mono<String> getParam(ServerHttpRequest request, String paramName) {
        return getParamByQueryString(request, paramName)
                .switchIfEmpty(getParamByHeader(request, paramName))
                .switchIfEmpty(getParamByBody(request, paramName));
    }

    public static Mono<String> getParamByQueryString(ServerHttpRequest request, String paramName) {
        String paramValue = request.getQueryParams().getFirst(paramName);
        return Objects.isNull(paramValue) ? Mono.empty() : Mono.just(paramValue);
    }

    private static Mono<String> getParamByHeader(ServerHttpRequest request, String paramName) {
        String paramValue = request.getHeaders().getFirst(paramName);
        return Objects.isNull(paramValue) ? Mono.empty() : Mono.just(paramValue);
    }

    public static Mono<String> getParamByBody(ServerHttpRequest request, String paramName) {
        MediaType contentType = request.getHeaders().getContentType();
        if (MediaType.APPLICATION_JSON.isCompatibleWith(contentType)) {
            return getParamByJson(request, paramName);
        } else if (MediaType.APPLICATION_FORM_URLENCODED.isCompatibleWith(contentType)) {
            return getParamByApplicationFormUrlEncoded(request, paramName);
        } else if (MediaType.MULTIPART_FORM_DATA.isCompatibleWith(contentType)) {
            return getParamByMultipartFormData(request, paramName);
        } else {
            return Mono.empty();
        }
    }

    public static Mono<String> getParamByJson(ServerHttpRequest request, String paramName) {
        return request.getBody()
                .collectList()
                .map(dataBuffers -> {
                    DataBufferFactory dataBufferFactory = new DefaultDataBufferFactory();
                    DataBuffer join = dataBufferFactory.join(dataBuffers);
                    byte[] content = new byte[join.readableByteCount()];
                    join.read(content);
                    DataBufferUtils.release(join);
                    return new String(content, StandardCharsets.UTF_8);
                })
                .flatMap(jsonString -> {
                    try {
                        JSONObject jsonObject = JSON.parseObject(jsonString);
                        String paramValue = jsonObject.getString(paramName);
                        return Objects.isNull(paramValue) ? Mono.empty() : Mono.just(paramValue);
                    } catch (Exception e) {
                        return Mono.error(e);
                    }
                });
    }

    public static Mono<String> getParamByApplicationFormUrlEncoded(ServerHttpRequest request, String paramName) {
        Mono<MultiValueMap<String, String>> cache = initFormData(request);
        return cache.map(multiValueMap -> multiValueMap.get(paramName))
                .flatMap(partList -> {
                    if (CollectionUtils.isEmpty(partList)) {
                        return Mono.empty();
                    }
                    return partList.stream()
                            .findFirst()
                            .map(Mono::just)
                            .orElse(Mono.empty());
                });
    }

    public static Mono<MultiValueMap<String, String>> initFormData(ServerHttpRequest request) {
        HttpMessageReader<MultiValueMap<String, String>> multiValueMapHttpMessageReader = ServerCodecConfigurer.create()
                .getReaders()
                .stream()
                .filter(reader -> reader.canRead(FORM_DATA_TYPE, MediaType.APPLICATION_FORM_URLENCODED))
                .findFirst()
                .map(reader -> (HttpMessageReader<MultiValueMap<String, String>>) reader)
                .orElseThrow(() -> new IllegalStateException("No form data HttpMessageReader."));
        return multiValueMapHttpMessageReader
                .readMono(FORM_DATA_TYPE, request, Hints.none())
                .switchIfEmpty(EMPTY_FORM_DATA)
                .cache();
    }

    public static Mono<String> getParamByMultipartFormData(ServerHttpRequest request, String paramName) {
        Mono<MultiValueMap<String, Part>> cache = initMultipartData(request);
        return cache.map(multiValueMap -> multiValueMap.get(paramName))
                .flatMap(partList -> {
                    if (CollectionUtils.isEmpty(partList)) {
                        return Mono.empty();
                    }
                    return partList.stream()
                            .filter(FormFieldPart.class::isInstance)
                            .map(part -> ((FormFieldPart) part).value())
                            .findFirst()
                            .map(Mono::just)
                            .orElse(Mono.empty());
                });
    }

    public static Mono<MultiValueMap<String, Part>> initMultipartData(ServerHttpRequest request) {
        HttpMessageReader<MultiValueMap<String, Part>> multiValueMapHttpMessageReader = ServerCodecConfigurer.create()
                .getReaders()
                .stream()
                .filter(reader -> reader.canRead(MULTIPART_DATA_TYPE, MediaType.MULTIPART_FORM_DATA))
                .findFirst()
                .map(reader -> (HttpMessageReader<MultiValueMap<String, Part>>) reader)
                .orElseThrow(() -> new IllegalStateException("No multipart HttpMessageReader."));
        return multiValueMapHttpMessageReader
                .readMono(MULTIPART_DATA_TYPE, request, Hints.none())
                .switchIfEmpty(EMPTY_MULTIPART_DATA)
                .cache();
    }
}
