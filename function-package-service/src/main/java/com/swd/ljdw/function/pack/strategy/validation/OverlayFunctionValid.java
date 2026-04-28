//package com.swd.ljdw.function.pack.strategy.validation;
//
//import com.swd.ljdw.function.pack.service.FunctionOverlayService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
///**
// * @Description 功能校验-叠加型（普通录音，高清录音）
// * @Author ZCone
// * @Since 2023/4/24 16:59
// */
//@Slf4j
//@Component
//public class OverlayFunctionValid implements FunctionValid {
//
//    @Autowired
//    private FunctionOverlayService functionOverlayService;
//
//    @Override
//    public void valid(Long carId, String funcCode) {
////        ClientVoiceBalanceVo voiceBalanceVo = clientFunctionOverlayService.getVoiceBalance(carId, funcCode, DateTimeUtil.getUTCNowTime());
////        if (Objects.isNull(voiceBalanceVo) || voiceBalanceVo.getVoiceTotalTime() - voiceBalanceVo.getVoiceBalance() == 0) {
////            log.debug("切面功能校验-录音余额不足，carId={}", carId);
////            throw new BaseException(FunctionPackageErrorType.VOICE_NUM_NOT_ENOUGH);
////        }
//    }
//
//}
