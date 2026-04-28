package com.swd.ljdw.general.service.mq.remote.honor.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class HonorPushMessageResponse extends BaseHonorResponse {
    private HonorPushResponseData data;

    @Getter
    @Setter
    public static class HonorPushResponseData {
        private Boolean sendResult;
        private String requestId;
        private List<String> failTokens;
        private List<String> expireTokens;
    }
}
