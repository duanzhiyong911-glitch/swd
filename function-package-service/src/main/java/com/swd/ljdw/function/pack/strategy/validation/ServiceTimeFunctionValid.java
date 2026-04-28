//package com.swd.ljdw.function.pack.strategy.validation;
//
//import cn.hutool.core.text.CharSequenceUtil;
//import com.swd.ljdw.commons.util.DateTimeUtil;
//import com.swd.ljdw.function.pack.entity.pojo.car.ToClientCarServiceVo;
//////import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//
//import java.util.Objects;
//
///**
// * @Description 功能校验-服务时长
// * @Author ZCone
// * @Since 2023/4/24 17:02
// */
//@Slf4j
//@Component
//public class ServiceTimeFunctionValid implements FunctionValid {
//
////    @Autowired
////    private ToClientCarService clientCarService;
//
//    @Override
//    public void valid(Long carId, String funcCode) {
//        ToClientCarServiceVo carServiceVo = new ToClientCarServiceVo();
////        ToClientCarServiceVo carServiceVo = clientCarService.getByCarId(carId);
//        if (Objects.isNull(carServiceVo)) {
//            log.debug("切面功能校验-不属于C端设备，carId={}", carId);
//            throw new BaseException(FunctionPackageErrorType.CAR_IS_NOT_BELONG_TO_CLIENT);
//        }
//        String expTime = carServiceVo.getExpTime();
//        if (CharSequenceUtil.isNotBlank(expTime) && DateTimeUtil.compare_date(expTime, DateTimeUtil.getUTCNowTime())) {
//            log.debug("切面功能校验-服务时长已到期，carId={}", carId);
//            throw new BaseException(FunctionPackageErrorType.CLIENT_SERVICE_TIME_EXPIRED);
//        }
//    }
//
//}
