package com.swd.ljdw.general.strategy.vivo;

import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.constant.PushConstant;
import com.swd.ljdw.general.entity.dto.mq.push.vivo.VivoPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.vivo.VivoPushVO;
import com.swd.ljdw.general.service.mq.remote.common.ResponseDTO;
import com.swd.ljdw.general.service.mq.remote.vivo.service.IVivoPushRequestService;
import com.swd.ljdw.general.strategy.PushStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VivoPushStrategyImpl implements PushStrategy<VivoPushDTO, VivoPushVO> {

    @Autowired
    private IVivoPushRequestService vivoPushRequestService;

    @Override
    public PushTypeEnum getTypeInfo() {
        return PushTypeEnum.VIVO;
    }

    @Override
    public VivoPushVO doPushMessage(VivoPushDTO pushDTO) {
        VivoPushVO vivoPushVO = new VivoPushVO();
        try {
            ResponseDTO responseDTO = vivoPushRequestService.pushMessage(pushDTO);
            vivoPushVO.setRes(responseDTO.isSuccess() ? PushConstant.PUSH_SUCCESS_CODE : PushConstant.PUSH_FAIL_CODE);
            vivoPushVO.setMsg(responseDTO.getErrMessage());

            // 处理无效用户
            if (responseDTO.getInvalidToken() != null && responseDTO.getInvalidToken().contains(pushDTO.getClientId())) {
                vivoPushVO.setRes(PushConstant.PUSH_DEVICE_INVALID_CODE);
                vivoPushVO.setMsg("设备token失效");
            }
        } catch (Exception ex) {
            vivoPushVO.setRes(PushConstant.PUSH_FAIL_CODE);
            vivoPushVO.setMsg(ex.getMessage());
        }

        return vivoPushVO;
    }
}
