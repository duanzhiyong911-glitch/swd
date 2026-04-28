package com.swd.ljdw.function.pack.strategy.ship;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.function.pack.constant.FunctionIdConstant;
import com.swd.ljdw.function.pack.constant.ValidTypeConstant;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionServerTime;
import com.swd.ljdw.function.pack.service.FunctionServerTimeService;
import com.swd.ljdw.function.pack.service.FunctionService;
import com.swd.ljdw.function.pack.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * @ClassName RelateFriendsShip
 * @Author wuyz
 * @Date 2023/6/13 9:57
 **/
@Slf4j
@Component
public class ServiceLongShip implements Ship {

    @Autowired
    private FunctionService functionService;

    @Autowired
    private FunctionServerTimeService functionServerTimeService;

    @Override
    public void ship(ClientOrderPackageLog pack, ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        log.info("服务时长开始发货,packId={},carId={}", pack.getPackId(), carId);
        //绑定车辆和功能
        functionService.bindCarAndFunction(functionRuleLog, carId);
        //生成服务时长功能详情
        generateServiceLongDetail(functionRuleLog, carId);
        //如果是关联好友服务，需另外加处理
        if (functionRuleLog.getFuncId().compareTo(FunctionIdConstant.phone_service_relate) == 0) {
            functionServerTimeService.updateRelateStatus(carId);
        }
    }

    private void generateServiceLongDetail(ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        Date date = DateUtils.getCurrentDayHour();
        Long funcId = functionRuleLog.getFuncId();
        LambdaQueryWrapper<ClientFunctionServerTime> query = Wrappers.lambdaQuery(ClientFunctionServerTime.class)
                .eq(ClientFunctionServerTime::getCarId, carId)
                .eq(ClientFunctionServerTime::getFuncId, funcId)
                .ge(ClientFunctionServerTime::getExpireTime, date)
                .orderByAsc(ClientFunctionServerTime::getExpireTime);
        List<ClientFunctionServerTime> list = functionServerTimeService.list(query);
        Date validDate = null;
        Date expireDate = null;
        if (CollectionUtil.isEmpty(list)) {
            validDate = DateUtils.getCurrentDayHour();
            if (ValidTypeConstant.NEXT_MONTH.compareTo(functionRuleLog.getValidType()) == 0) {
                validDate = DateUtils.getNextMonthZeroTime(carId, validDate);
            }
            expireDate = DateUtils.calculateExpireTime(functionRuleLog.getValidDurationUnit(), functionRuleLog.getValidDuration(), validDate);
            ClientFunctionServerTime clientFunctionServerTime = buildServiceLong(carId, funcId, validDate, expireDate);
            functionServerTimeService.save(clientFunctionServerTime);
        } else {
            ClientFunctionServerTime last = list.get(list.size() - 1);
            if (ValidTypeConstant.CURRENT_MONTH.compareTo(functionRuleLog.getValidType()) == 0) {
                validDate = last.getExpireTime();
            } else if (ValidTypeConstant.NEXT_MONTH.compareTo(functionRuleLog.getValidType()) == 0) {
                //暂时没有次月生效的业务，暂不做处理
                validDate = last.getExpireTime();
            }
            expireDate = DateUtils.calculateExpireTime(functionRuleLog.getValidDurationUnit(), functionRuleLog.getValidDuration(), validDate);
            ClientFunctionServerTime clientFunctionServerTime = buildServiceLong(carId, funcId, validDate, expireDate);
            functionServerTimeService.save(clientFunctionServerTime);
        }
    }

    private ClientFunctionServerTime buildServiceLong(Long carId, Long funcId, Date validDate, Date expireDate) {
        return ClientFunctionServerTime.builder()
                .carId(carId)
                .funcId(funcId)
                .validTime(validDate)
                .expireTime(expireDate)
                .build();
    }
}
