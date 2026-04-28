package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionOverlay;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientVoiceBalanceVo;
import com.swd.ljdw.function.pack.mapper.core.ClientFunctionOverlayMapper;
import com.swd.ljdw.function.pack.service.FunctionOverlayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName ClientFunctionOverlayServiceImpl
 * @Author wuyz
 * @Date 2023/4/6 16:09
 **/
@Service
public class FunctionOverlayServiceImpl extends ServiceImpl<ClientFunctionOverlayMapper, ClientFunctionOverlay> implements FunctionOverlayService {

    @Autowired
    private ClientFunctionOverlayMapper clientFunctionOverlayMapper;

    @Override
    public ClientVoiceBalanceVo getVoiceBalance(Long carId, Long funcId, String time) {
        return clientFunctionOverlayMapper.getVoiceBalance(carId, funcId, time);
    }

    @Override
    public Integer updateVoiceTime(Long voiceUsedTime, Date utcNowTime, Long functionOverlayId) {
        ClientFunctionOverlay clientFunctionOverlay = new ClientFunctionOverlay();
        clientFunctionOverlay.setVoiceUsedTime(voiceUsedTime);
        clientFunctionOverlay.setUpdateTime(utcNowTime);
        LambdaQueryWrapper<ClientFunctionOverlay> wrapper = new LambdaQueryWrapper<ClientFunctionOverlay>()
                .eq(ClientFunctionOverlay::getId, functionOverlayId);
        return clientFunctionOverlayMapper.update(clientFunctionOverlay, wrapper);
    }

    @Override
    public Boolean validVoiceUnlimited(Long carId, Long funcId, String time) {
        ClientVoiceBalanceVo clientVoiceBalanceVo = clientFunctionOverlayMapper.getUnlimitedFunctionByCarFuncId(carId, funcId, time);
        return Objects.nonNull(clientVoiceBalanceVo);
    }

    @Override
    public ClientVoiceBalanceVo getUnlimitedFunctionByCarFuncId(Long carId, Long funcId, String time) {
        return clientFunctionOverlayMapper.getUnlimitedFunctionByCarFuncId(carId, funcId, time);
    }

    @Override
    public List<ClientVoiceBalanceVo> getAvailableVoices(Long carId, Long funcId, String time) {
        return clientFunctionOverlayMapper.getAvailableVoices(carId, funcId, time);
    }

    @Override
    public List<ClientFunctionOverlay> getAllAvailableVoiceBalance(Long carId, Long funcId) {
        Date utc = DateTimeUtil.getUTCDate();
        return clientFunctionOverlayMapper.getAllAvailableVoiceBalance(utc, carId, funcId);
    }

    @Override
    public void batchInsert(Long carId, Long funcId, List<ClientFunctionOverlay> voiceBalance) {
        for (ClientFunctionOverlay clientFunctionOverlay : voiceBalance) {
            clientFunctionOverlay.setVoiceTotalTime(clientFunctionOverlay.getVoiceTotalTime()- clientFunctionOverlay.getVoiceUsedTime());
            clientFunctionOverlay.setVoiceUsedTime(0L);
        }
        clientFunctionOverlayMapper.batchInsert(carId, funcId, voiceBalance);
    }

    @Override
    public void updateExpTime(Long id, Date expTime) {
        LambdaUpdateWrapper<ClientFunctionOverlay> update = Wrappers.lambdaUpdate(ClientFunctionOverlay.class)
                .set(ClientFunctionOverlay::getExpireTime, expTime)
                .eq(ClientFunctionOverlay::getId, id);
        this.update(null, update);
    }

}
