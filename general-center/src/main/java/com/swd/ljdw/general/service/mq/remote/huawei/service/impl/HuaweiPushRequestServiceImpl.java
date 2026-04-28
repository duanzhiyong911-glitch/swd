package com.swd.ljdw.general.service.mq.remote.huawei.service.impl;


import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.entity.dto.mq.push.huawei.HuaweiPushDTO;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.exception.InvalidAccessTokenException;
import com.swd.ljdw.general.service.mq.remote.huawei.client.HuaweiPushClient;
import com.swd.ljdw.general.service.mq.remote.huawei.config.HuaweiConfig;
import com.swd.ljdw.general.service.mq.remote.huawei.constant.HuaweiErrorCodeConstant;
import com.swd.ljdw.general.service.mq.remote.huawei.factory.HuaweiRequestFactory;
import com.swd.ljdw.general.service.mq.remote.huawei.request.BaseHuaweiRequest;
import com.swd.ljdw.general.service.mq.remote.huawei.request.PushMessageRequest;
import com.swd.ljdw.general.service.mq.remote.huawei.response.BaseHuaweiResponse;
import com.swd.ljdw.general.service.mq.remote.huawei.response.GetTokenResponse;
import com.swd.ljdw.general.service.mq.remote.huawei.service.IHuaweiPushRequestService;
import com.swd.ljdw.general.service.mq.remote.service.AccessTokenManager;
import com.swd.ljdw.general.service.mq.remote.service.ApiClient;
import com.swd.ljdw.general.service.mq.remote.service.impl.BaseRequestExecutingServiceImpl;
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
public class HuaweiPushRequestServiceImpl extends BaseRequestExecutingServiceImpl<HuaweiConfig> implements IHuaweiPushRequestService {

    @Autowired
    @Qualifier("huaweiAccessTokenManagerImpl")
    private AccessTokenManager<GetTokenResponse> accessTokenManager;

    @Resource
    private HuaweiRequestFactory huaweiRequestFactory;

    @Override
    public BaseHuaweiResponse pushMessage(HuaweiPushDTO pushDTO) {
        //创建请求
        PushMessageRequest request = huaweiRequestFactory.createPushMessageRequest(pushDTO);
        //根据配置创建client
        HuaweiPushClient huaweiPushClient = (HuaweiPushClient) getClient(PushTypeEnum.HUAWEI.getName(), pushDTO.getConfigName());
        //设置ACCESS_TOKEN
        setAccessToken(pushDTO, request);

        return executeRequest(huaweiPushClient, request);
    }

    private void setAccessToken(HuaweiPushDTO pushDTO, PushMessageRequest pushMessageRequest) {
        String accessToken = accessTokenManager.getOrRefreshAccessToken(pushDTO.getConfigName());
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", accessToken);
        pushMessageRequest.setHeaders(headers);
    }

    private <U extends BaseHuaweiResponse> U executeRequest(HuaweiPushClient huaweiPushClient, BaseHuaweiRequest<U> huaweiRequest) {
        final String apiUri = huaweiRequest.getApiUri();
        log.info("即将调用 HUAWEI 接口 {}", apiUri);

        U response;
        try {
            response = huaweiPushClient.execute(huaweiRequest);
        } catch (ApiInvocationException e) {
            log.warn("HUAWEI 接口 {} 调用失败。错误码：{}，错误消息：{}", apiUri, e.getErrorCode(), e.getErrorMessage());
            if (Objects.equals(e.getErrorCode(), HuaweiErrorCodeConstant.INVALID_OAUTH_TOKEN_CODE)) {
                throw new InvalidAccessTokenException();
            }
            throw e;
        } catch (Exception e) {
            log.error("执行 HUAWEI 接口时出现预期外异常：{}", e.getMessage(), e);
            throw e;
        }

        log.info("HUAWEI 接口 {} 调用成功", apiUri);
        return response;
    }

    @Override
    protected ApiClient<HuaweiConfig> createClient(HuaweiConfig apiConfig, String configName) {
        HuaweiConfig.HuaweiAccountConfig huaweiAccountConfig = apiConfig.getClients().get(configName);
        if (huaweiAccountConfig == null) {
            throw new IllegalArgumentException("HUAWEI 配置不存在，请检查配置文件");
        }
        return new HuaweiPushClient(apiConfig.getPushBaseUrl(), huaweiAccountConfig.getProjectId(), huaweiAccountConfig.getClientSecret(), huaweiAccountConfig.getClientId());
    }
}
