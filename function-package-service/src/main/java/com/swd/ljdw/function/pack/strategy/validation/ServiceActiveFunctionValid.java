//package com.swd.ljdw.function.pack.strategy.validation;
//
//import com.swd.ljdw.function.pack.constant.CarServiceStatusConstant;
//import com.swd.ljdw.function.pack.entity.pojo.car.ToClientCarServiceVo;
//////import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//
//import java.util.Objects;
//
///**
// * @Description 功能校验-服务激活
// * @Author ZCone
// * @Since 2023/4/24 17:00
// */
//@Slf4j
//@Component
//public class ServiceActiveFunctionValid implements FunctionValid {
//
////    @Autowired
////    private ToClientCarService clientCarService;
//
//    @Override
//    public void valid(Long carId, String funcCode) {
//        ToClientCarServiceVo carServiceVo = new ToClientCarServiceVo();
////        ToClientCarServiceVo carServiceVo = clientCarService.getByCarId(carId);
//        if (Objects.isNull(carServiceVo) || !Objects.equals(carServiceVo.getServiceStatus(), CarServiceStatusConstant.CAR_OPENED)) {
//            log.debug("切面功能校验-服务未激活，carId={}", carId);
//            throw new BaseException(FunctionPackageErrorType.CLIENT_SERVICE_IS_NOT_ACTIVE);
//        }
//    }
//
//}
