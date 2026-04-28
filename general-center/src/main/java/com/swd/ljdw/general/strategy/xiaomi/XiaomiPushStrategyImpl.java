package com.swd.ljdw.general.strategy.xiaomi;

import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.constant.PushConstant;
import com.swd.ljdw.general.entity.dto.mq.push.xiaomi.XiaomiPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.xiaomi.XiaomiPushVO;
import com.swd.ljdw.general.service.mq.remote.common.ResponseDTO;
import com.swd.ljdw.general.service.mq.remote.xiaomi.service.IXiaomiPushRequestService;
import com.swd.ljdw.general.strategy.PushStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class XiaomiPushStrategyImpl implements PushStrategy<XiaomiPushDTO, XiaomiPushVO> {

    @Autowired
    private IXiaomiPushRequestService xiaomiRequestService;

    @Override
    public PushTypeEnum getTypeInfo() {
        return PushTypeEnum.XIAOMI;
    }

    @Override
    public XiaomiPushVO doPushMessage(XiaomiPushDTO pushDTO) {
        XiaomiPushVO xiaomiPushVO = new XiaomiPushVO();
        try {
            ResponseDTO responseDTO = xiaomiRequestService.pushMessage(pushDTO);
            xiaomiPushVO.setRes(responseDTO.isSuccess() ? PushConstant.PUSH_SUCCESS_CODE : PushConstant.PUSH_FAIL_CODE);
            xiaomiPushVO.setMsg(responseDTO.getErrMessage());
        } catch (Exception ex) {
            xiaomiPushVO.setRes(PushConstant.PUSH_FAIL_CODE);
            xiaomiPushVO.setMsg(ex.getMessage());
        }

        return xiaomiPushVO;
    }
}
