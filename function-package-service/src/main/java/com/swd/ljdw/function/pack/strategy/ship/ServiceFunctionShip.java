package com.swd.ljdw.function.pack.strategy.ship;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.function.pack.constant.CarServiceStatusConstant;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.car.ToClientCarServiceVo;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.service.feign.ClientCarServiceService;
import com.swd.ljdw.function.pack.service.FunctionService;
import com.swd.ljdw.function.pack.service.ClientOrderService;
import com.swd.ljdw.function.pack.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @ClassName ServicePackageShip
 * @Author wuyz
 * @Date 2022/11/25 15:10
 **/
@Slf4j
@Component
public class ServiceFunctionShip implements Ship {

    @Autowired
    private FunctionService functionService;

    @Autowired
    private ClientOrderService clientOrderService;

    @Autowired
    private ClientCarServiceService clientCarServiceService;

    @Override
    public void ship(ClientOrderPackageLog pack, ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        log.info("服务型功能开始发货,packId={},carId={}", pack.getPackId(), carId);
        //绑定车辆和功能
        functionService.bindCarAndFunction(functionRuleLog, carId);
        //生成服务型功能详情
        generateServiceDetail(functionRuleLog, carId);
    }

    private void generateServiceDetail(ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        ToClientCarServiceVo carService = clientCarServiceService.getByCarId(carId);
        Date expTime = null;
        if (StrUtil.isBlank(carService.getExpTime()) || CarServiceStatusConstant.CAR_NOT_OPENED.equals(carService.getServiceStatus())) {
            expTime = DateUtils.getCurrentDayHour();
        } else {
            expTime = DateUtil.parse(carService.getExpTime());
        }
        Date expireTime = calculateExpireTime(expTime, functionRuleLog.getParam());
        clientCarServiceService.updateExpTime(carService.getCarId(), expireTime);
    }

    public Date calculateExpireTime(Date expireTime, Integer day) {
        Date date = DateUtils.getCurrentDayHour();
        if (expireTime.after(date)) {
            expireTime = DateUtil.offset(expireTime, DateField.DAY_OF_YEAR, day);
        } else {
            expireTime = DateUtil.offset(date, DateField.DAY_OF_YEAR, day);
        }
        return expireTime;
    }


}
