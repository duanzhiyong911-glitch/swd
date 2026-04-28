//package com.swd.ljdw.function.pack.strategy.validation;
//
//import com.swd.ljdw.function.pack.service.FunctionLevelService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
///**
// * @Description 功能校验-等级型（定位间隔，轨迹可查范围）
// * @Author ZCone
// * @Since 2023/4/24 16:59
// */
//@Slf4j
//@Component
//public class LevelFunctionValid implements FunctionValid {
//
//    @Autowired
//    private FunctionLevelService functionLevelService;
//
//    @Override
//    public void valid(Long carId, String funcCode) {
////        List<ClientFunctionLevel> clientFunctionLevels = clientFunctionLevelService.getFuncParamByFuncCode(carId, funcCode, DateTimeUtil.getUTCNowTime());
////        if (CollectionUtils.isEmpty(clientFunctionLevels)) {
////            log.debug("切面功能校验-等级型功能受限，carId={}", carId);
////            throw new BaseException(FunctionPackageErrorType.FUNCTION_IS_LIMITED);
////        }
//    }
//
//}
