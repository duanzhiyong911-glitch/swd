package com.swd.ljdw.general.strategy.honor;


import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.constant.PushConstant;
import com.swd.ljdw.general.entity.dto.mq.push.honor.HonorPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.honor.HonorPushVO;
import com.swd.ljdw.general.service.mq.remote.honor.constant.HonorErrorCodeConstant;
import com.swd.ljdw.general.service.mq.remote.honor.response.HonorPushMessageResponse;
import com.swd.ljdw.general.service.mq.remote.honor.service.IHonorPushRequestService;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.strategy.PushStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class HonorPushStrategyImpl implements PushStrategy<HonorPushDTO, HonorPushVO> {

    @Autowired
    private IHonorPushRequestService honorPushRequestService;

    @Override
    public PushTypeEnum getTypeInfo() {
        return PushTypeEnum.HONOR;
    }

    @Override
    public HonorPushVO doPushMessage(HonorPushDTO pushDTO) {
        HonorPushVO honorPushVO = new HonorPushVO();
        try {
            HonorPushMessageResponse response = (HonorPushMessageResponse) honorPushRequestService.pushMessage(pushDTO);
            honorPushVO.setMsg(response.getMessage());
            HonorPushMessageResponse.HonorPushResponseData data = response.getData();
            honorPushVO.setRequestId(data.getRequestId());

            if (data.getSendResult() && Objects.equals(response.getCode(), HonorErrorCodeConstant.SUCCESS)) {
                honorPushVO.setRes(PushConstant.PUSH_SUCCESS_CODE);
            } else {
                honorPushVO.setRes(PushConstant.PUSH_FAIL_CODE);
            }

            //推送失败的设备
            if (data.getFailTokens().contains(pushDTO.getClientId())) {
                honorPushVO.setRes(PushConstant.PUSH_FAIL_CODE);
            }

            //设备token失效
            if (data.getExpireTokens().contains(pushDTO.getClientId())) {
                honorPushVO.setRes(PushConstant.PUSH_DEVICE_INVALID_CODE);
                honorPushVO.setMsg("设备TOKEN失效");
            }

        } catch (ApiInvocationException ex) {
            honorPushVO.setRes(PushConstant.PUSH_FAIL_CODE);
            honorPushVO.setMsg(ex.getErrorMessage());
        } catch (Exception ex) {
            honorPushVO.setRes(PushConstant.PUSH_FAIL_CODE);
            honorPushVO.setMsg(ex.getMessage());
        }

        return honorPushVO;
    }
}
