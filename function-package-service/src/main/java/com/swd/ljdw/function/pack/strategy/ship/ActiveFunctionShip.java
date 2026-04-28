package com.swd.ljdw.function.pack.strategy.ship;

import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.service.feign.ClientCarServiceService;
import com.swd.ljdw.function.pack.service.FunctionService;
import com.swd.ljdw.function.pack.service.ClientOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @ClassName BasePackageShip
 * @Author wuyz
 * @Date 2022/11/28 15:12
 **/
@Slf4j
@Component
public class ActiveFunctionShip implements Ship{

    @Autowired
    private ClientCarServiceService clientCarServiceService;

    @Autowired
    private FunctionService functionService;

    @Autowired
    private ClientOrderService clientOrderService;

    @Override
    public void ship(ClientOrderPackageLog pack, ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        log.info("激活功能开始发货,packId={},carId={}", pack.getPackId(), carId);
        //修改车辆服务信息 将未激活改为激活
        clientCarServiceService.updateCarServiceInfo(carId);
    }
}
