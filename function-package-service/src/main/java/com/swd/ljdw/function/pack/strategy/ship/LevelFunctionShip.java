package com.swd.ljdw.function.pack.strategy.ship;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.function.pack.constant.ValidDurationUnitConstant;
import com.swd.ljdw.function.pack.constant.ValidTypeConstant;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionLevel;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.service.FunctionLevelService;
import com.swd.ljdw.function.pack.service.FunctionService;
import com.swd.ljdw.function.pack.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName LevelPackageShip
 * @Author wuyz
 * @Date 2022/11/25 11:18
 **/
@Slf4j
@Component
public class LevelFunctionShip implements Ship {

    @Autowired
    private FunctionService functionService;

    @Autowired
    private FunctionLevelService functionLevelService;

    @Override
    public void ship(ClientOrderPackageLog pack, ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        log.info("等级型功能开始发货,packId={},carId={}", pack.getPackId(), carId);
        //绑定车辆和功能
        functionService.bindCarAndFunction(functionRuleLog, carId);
        //生成等级功能详情
        generateLevelDetail(pack, functionRuleLog, carId);
    }

    public void generateLevelDetail(ClientOrderPackageLog pack, ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        Date date = DateUtils.getCurrentDayHour();
        Long funcId = functionRuleLog.getFuncId();
        LambdaQueryWrapper<ClientFunctionLevel> query = Wrappers.lambdaQuery(ClientFunctionLevel.class)
                .eq(ClientFunctionLevel::getCarId, carId)
                .eq(ClientFunctionLevel::getFuncId, funcId)
                .eq(ClientFunctionLevel::getParam, functionRuleLog.getParam())
                .ge(ClientFunctionLevel::getExpireTime, date)
                .orderByAsc(ClientFunctionLevel::getExpireTime);
        List<ClientFunctionLevel> list = functionLevelService.list(query);
        Date validDate = null;
        Date expireDate = null;
        Date repeatExpireDate = null;
        if (CollectionUtil.isEmpty(list)) {
            validDate = DateUtils.getCurrentDayHour();
            if (ValidTypeConstant.NEXT_MONTH.compareTo(functionRuleLog.getValidType()) == 0) {
                validDate = DateUtils.getNextMonthZeroTime(carId, validDate);
            }
            expireDate = DateUtils.calculateExpireTime(functionRuleLog.getValidDurationUnit(), functionRuleLog.getValidDuration(), validDate);
            ClientFunctionLevel clientFunctionLevel = buildFunctionLevel(carId, funcId, functionRuleLog, validDate, expireDate);
            functionLevelService.save(clientFunctionLevel);
        } else {
            //购买当月生效且当前没有生效中的功能（待生效的往后顺延）
            Date firstDay = DateUtils.getNextMonthZeroTime(carId, DateUtils.getCurrentDayHour());
            //顺延标识
            Boolean flag = Boolean.FALSE;
            ClientFunctionLevel beforeFirstDay = list.stream()
                    .filter(level -> (level.getExpireTime().before(firstDay))
                            && level.getValidTime().before(firstDay))
                    .max(Comparator.comparing(ClientFunctionLevel::getExpireTime))
                    .orElse(null);

            ClientFunctionLevel betweenFirstDay = list.stream().filter(level -> level.getValidTime().before(firstDay) &&
                    (level.getExpireTime().after(firstDay) || level.getExpireTime().compareTo(firstDay) == 0))
                    .findFirst()
                    .orElse(null);

            ClientFunctionLevel afterFirstDay = list.stream().filter(level -> level.getExpireTime().after(firstDay)
                    && (level.getValidTime().after(firstDay) || level.getValidTime().compareTo(firstDay) == 0))
                    .max(Comparator.comparing(ClientFunctionLevel::getExpireTime))
                    .orElse(null);

            ClientFunctionLevel lastClientFunctionLevel = list.get(list.size() - 1);
            if (ValidTypeConstant.CURRENT_MONTH.compareTo(functionRuleLog.getValidType()) == 0) {
                if (Objects.isNull(beforeFirstDay)) {
                    if (Objects.isNull(betweenFirstDay)) {
                        validDate = DateUtils.getCurrentDayHour();
                        flag = true;
                    } else {
                        if (Objects.isNull(afterFirstDay)) {
                            validDate = betweenFirstDay.getExpireTime();
                        } else {
                            validDate = afterFirstDay.getExpireTime();
                        }
                    }

                } else {
                    if (Objects.isNull(betweenFirstDay)) {
                        validDate = beforeFirstDay.getExpireTime();
                        flag = true;
                    } else {
                        if (Objects.isNull(afterFirstDay)) {
                            validDate = betweenFirstDay.getExpireTime();
                        } else {
                            validDate = afterFirstDay.getExpireTime();
                        }
                    }
                }
                expireDate = DateUtils.calculateExpireTime(functionRuleLog.getValidDurationUnit(), functionRuleLog.getValidDuration(), validDate);
                if (flag && expireDate.after(firstDay)) {
                    expireDate = DateUtils.getNextMonthZeroTime(carId, validDate);
                    repeatExpireDate = DateUtils.calculateExpireTime(functionRuleLog.getValidDurationUnit(), functionRuleLog.getValidDuration(), validDate);
                }
                //新增功能记录
                ClientFunctionLevel clientFunctionLevel = buildFunctionLevel(carId, funcId, functionRuleLog, validDate, expireDate);
                functionLevelService.save(clientFunctionLevel);
                //顺延重叠部分
                if (Objects.nonNull(repeatExpireDate) && repeatExpireDate.after(DateUtils.getNextMonthZeroTime(carId, validDate))) {
                    postponeRepeatDay(firstDay, repeatExpireDate, list, carId, funcId, functionRuleLog);
                }
            } else if (ValidTypeConstant.NEXT_MONTH.compareTo(functionRuleLog.getValidType()) == 0) {
                if (Objects.isNull(afterFirstDay)) {
                    if (Objects.isNull(betweenFirstDay)) {
                        validDate = DateUtils.getNextMonthZeroTime(carId, DateUtils.getCurrentDayHour());
                    } else {
                        validDate = betweenFirstDay.getExpireTime();
                    }
                } else {
                    validDate = afterFirstDay.getExpireTime();
                }
                expireDate = DateUtils.calculateExpireTime(functionRuleLog.getValidDurationUnit(), functionRuleLog.getValidDuration(), validDate);
                ClientFunctionLevel clientFunctionLevel = buildFunctionLevel(carId, funcId, functionRuleLog, validDate, expireDate);
                functionLevelService.save(clientFunctionLevel);
            } else {
                //新增功能记录
                validDate = lastClientFunctionLevel.getExpireTime();
                expireDate = DateUtils.calculateExpireTime(functionRuleLog.getValidDurationUnit(), functionRuleLog.getValidDuration(), validDate);
                ClientFunctionLevel clientFunctionLevel = buildFunctionLevel(carId, funcId, functionRuleLog, validDate, expireDate);
                functionLevelService.save(clientFunctionLevel);
            }
        }
    }

    private void postponeRepeatDay(Date starDate, Date newExpireDate, List<ClientFunctionLevel> list, Long carId, Long funcId, ClientOrderPackageFunctionRuleLog functionRuleLog) {
        int day = (int) DateUtil.between(starDate, newExpireDate, DateUnit.DAY);
        ClientFunctionLevel last = list.get(list.size() - 1);
        Date expireDate = DateUtils.calculateExpireTime(ValidDurationUnitConstant.DAY, day, last.getExpireTime());
        ClientFunctionLevel clientFunctionLevel = buildFunctionLevel(carId, funcId, functionRuleLog, last.getExpireTime(), expireDate);
        functionLevelService.save(clientFunctionLevel);
    }


    private ClientFunctionLevel buildFunctionLevel(Long carId, Long funcId, ClientOrderPackageFunctionRuleLog functionRuleLog, Date validDate, Date expireDate) {
        return ClientFunctionLevel.builder()
                .carId(carId)
                .funcId(funcId)
                .param(functionRuleLog.getParam())
                .validTime(validDate)
                .expireTime(functionRuleLog.getValidDuration().compareTo(999999) == 0 ? DateUtil.parse("2099-01-01 00:00:00") : expireDate)
                .build();
    }
}
