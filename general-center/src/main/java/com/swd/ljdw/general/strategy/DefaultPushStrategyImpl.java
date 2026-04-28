package com.swd.ljdw.general.strategy;


import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.entity.dto.mq.push.jg.JGPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.jg.JGPushVO;
import com.swd.ljdw.general.service.mq.remote.jpush.JpushClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DefaultPushStrategyImpl implements PushStrategy<JGPushDTO, JGPushVO> {

    @Override
    public PushTypeEnum getTypeInfo() {
        return PushTypeEnum.JI_GUANG;
    }

    @Override
    public JGPushVO doPushMessage(JGPushDTO jgPushDTO) {
        return JpushClientUtil.sendToRegistrationId(jgPushDTO);
    }
}
