package com.swd.ljdw.general.strategy.huawei;

import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.constant.PushConstant;
import com.swd.ljdw.general.entity.dto.mq.push.huawei.HuaweiPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.huawei.HuaweiPushVO;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.service.mq.remote.huawei.constant.HuaweiErrorCodeConstant;
import com.swd.ljdw.general.service.mq.remote.huawei.response.BaseHuaweiResponse;
import com.swd.ljdw.general.service.mq.remote.huawei.service.IHuaweiPushRequestService;
import com.swd.ljdw.general.strategy.PushStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class HuaweiPushStrategyImpl implements PushStrategy<HuaweiPushDTO, HuaweiPushVO> {

    @Autowired
    private IHuaweiPushRequestService huaweiRequestService;

    @Override
    public PushTypeEnum getTypeInfo() {
        return PushTypeEnum.HUAWEI;
    }

    @Override
    public HuaweiPushVO doPushMessage(HuaweiPushDTO pushDTO) {
        HuaweiPushVO huaweiPushVO = new HuaweiPushVO();
        try {
            BaseHuaweiResponse response = huaweiRequestService.pushMessage(pushDTO);
            huaweiPushVO.setRes(Objects.equals(response.getCode(), HuaweiErrorCodeConstant.SUCCESS_CODE) ? PushConstant.PUSH_SUCCESS_CODE : PushConstant.PUSH_FAIL_CODE);
            huaweiPushVO.setMsg(response.getMsg());
            huaweiPushVO.setRequestId(response.getRequestId());
        } catch (ApiInvocationException ex) {
            huaweiPushVO.setRes(PushConstant.PUSH_FAIL_CODE);
            huaweiPushVO.setMsg(ex.getErrorMessage());
        } catch (Exception ex) {
            huaweiPushVO.setRes(PushConstant.PUSH_FAIL_CODE);
            huaweiPushVO.setMsg(ex.getMessage());
        }

        return huaweiPushVO;
    }
}
