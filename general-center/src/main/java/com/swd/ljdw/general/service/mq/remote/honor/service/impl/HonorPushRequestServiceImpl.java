package com.swd.ljdw.general.service.mq.remote.honor.service.impl;

import cn.hutool.core.date.DateUtil;

import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.entity.dto.mq.push.honor.HonorPushDTO;
import com.swd.ljdw.general.service.mq.remote.honor.client.HonorPushClient;
import com.swd.ljdw.general.service.mq.remote.honor.config.HonorConfig;
import com.swd.ljdw.general.service.mq.remote.honor.constant.HonorErrorCodeConstant;
import com.swd.ljdw.general.service.mq.remote.honor.factory.HonorRequestFactory;
import com.swd.ljdw.general.service.mq.remote.honor.request.BaseHonorRequest;
import com.swd.ljdw.general.service.mq.remote.honor.request.HonorGetTokenResponse;
import com.swd.ljdw.general.service.mq.remote.honor.request.HonorPushMessageRequest;
import com.swd.ljdw.general.service.mq.remote.honor.response.BaseHonorResponse;
import com.swd.ljdw.general.service.mq.remote.honor.response.HonorPushMessageResponse;
import com.swd.ljdw.general.service.mq.remote.honor.service.IHonorPushRequestService;
import com.swd.ljdw.general.service.mq.remote.service.AccessTokenManager;
import com.swd.ljdw.general.service.mq.remote.service.ApiClient;
import com.swd.ljdw.general.service.mq.remote.service.impl.BaseRequestExecutingServiceImpl;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.exception.InvalidAccessTokenException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class HonorPushRequestServiceImpl extends BaseRequestExecutingServiceImpl<HonorConfig> implements IHonorPushRequestService {

    @Autowired
    @Qualifier("honorAccessTokenManagerImpl")
    private AccessTokenManager<HonorGetTokenResponse> accessTokenManager;

    @Resource
    private HonorRequestFactory honorRequestFactory;

    @Override
    public HonorPushMessageResponse pushMessage(HonorPushDTO pushDTO) {
        //创建请求
        HonorPushMessageRequest request = honorRequestFactory.createPushMessageRequest(pushDTO);
        //根据配置创建client
        HonorPushClient honorPushClient = (HonorPushClient) getClient(PushTypeEnum.HONOR.getName(), pushDTO.getConfigName());
        //设置ACCESS_TOKEN
        setAccessToken(pushDTO, request);

        return executeRequest(honorPushClient, request);
    }

    private void setAccessToken(HonorPushDTO pushDTO, HonorPushMessageRequest pushMessageRequest) {
        String accessToken = accessTokenManager.getOrRefreshAccessToken(pushDTO.getConfigName());
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", accessToken);
        headers.put("timestamp", String.valueOf(DateUtil.current()));
        pushMessageRequest.setHeaders(headers);
    }

    private <U extends BaseHonorResponse> U executeRequest(HonorPushClient honorPushClient, BaseHonorRequest<U> honorRequest) {
        return executeRequest(honorPushClient, honorRequest, true);
    }

    private <U extends BaseHonorResponse> U executeRequest(HonorPushClient honorPushClient, BaseHonorRequest<U> honorRequest, boolean refreshToken) {
        final String apiUri = honorRequest.getApiUri();
        log.info("即将调用 HONOR 接口 {}", apiUri);

        U response;
        try {
            response = honorPushClient.execute(honorRequest);
        } catch (ApiInvocationException e) {
            log.warn("HONOR 接口 {} 调用失败。错误码：{}，错误消息：{}", apiUri, e.getErrorCode(), e.getErrorMessage());
            if (Objects.equals(e.getErrorCode(), String.valueOf(HonorErrorCodeConstant.AUTHENTICATION_FAILED)) || Objects.equals(e.getErrorCode(), String.valueOf(HonorErrorCodeConstant.ALL_TOKENS_INVALID))) {
                throw new InvalidAccessTokenException();
            }
            throw e;
        } catch (Exception e) {
            log.error("执行 HONOR 接口时出现预期外异常：{}", e.getMessage(), e);
            throw e;
        }

        log.info("HONOR 接口 {} 调用成功", apiUri);
        return response;
    }

    @Override
    protected ApiClient<HonorConfig> createClient(HonorConfig apiConfig, String configName) {
        HonorConfig.HonorAccountConfig honorAccountConfig = apiConfig.getClients().get(configName);
        if (honorAccountConfig == null) {
            throw new IllegalArgumentException("HONOR 配置不存在，请检查配置文件");
        }
        return new HonorPushClient(apiConfig.getPushBaseUrl(), honorAccountConfig.getClientSecret(), honorAccountConfig.getClientId());
    }
}