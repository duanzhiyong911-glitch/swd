package com.swd.ljdw.general.strategy.oppo;


import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.constant.PushConstant;
import com.swd.ljdw.general.entity.dto.mq.push.oppo.OppoPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.oppo.OppoPushVO;
import com.swd.ljdw.general.service.mq.remote.common.ResponseDTO;
import com.swd.ljdw.general.service.mq.remote.oppo.service.IOppoPushRequestService;
import com.swd.ljdw.general.strategy.PushStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OppoPushStrategyImpl implements PushStrategy<OppoPushDTO, OppoPushVO> {

    @Autowired
    private IOppoPushRequestService oppoPushRequestService;

    @Override
    public PushTypeEnum getTypeInfo() {
        return PushTypeEnum.OPPO;
    }

    @Override
    public OppoPushVO doPushMessage(OppoPushDTO pushDTO) {
        OppoPushVO oppoPushVO = new OppoPushVO();
        try {
            ResponseDTO responseDTO = oppoPushRequestService.pushMessage(pushDTO);
            oppoPushVO.setRes(responseDTO.isSuccess() ? PushConstant.PUSH_SUCCESS_CODE : PushConstant.PUSH_FAIL_CODE);
            oppoPushVO.setMsg(responseDTO.getErrMessage());
        } catch (Exception ex) {
            oppoPushVO.setRes(PushConstant.PUSH_FAIL_CODE);
            oppoPushVO.setMsg(ex.getMessage());
        }

        return oppoPushVO;
    }
}
