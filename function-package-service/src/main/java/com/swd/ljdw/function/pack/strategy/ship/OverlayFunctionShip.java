package com.swd.ljdw.function.pack.strategy.ship;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.function.pack.constant.ValidDurationUnitConstant;
import com.swd.ljdw.function.pack.constant.ValidTypeConstant;
import com.swd.ljdw.function.pack.constant.VoicePackTypeConstant;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionOverlay;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.service.FunctionOverlayService;
import com.swd.ljdw.function.pack.service.FunctionService;
import com.swd.ljdw.function.pack.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;

/**
 * @ClassName OverlayPackageShip
 * @Author wuyz
 * @Date 2022/11/25 14:57
 **/
@Slf4j
@Component
public class OverlayFunctionShip implements Ship {

    @Autowired
    private FunctionService functionService;

    @Autowired
    private FunctionOverlayService functionOverlayService;

    @Override
    public void ship(ClientOrderPackageLog pack, ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        log.info("叠加型功能开始发货,packId={},carId={}", pack.getPackId(), carId);
        //绑定车辆和功能
        functionService.bindCarAndFunction(functionRuleLog, carId);
        //生成叠加功能详情
        generateOverlayDetail(pack, functionRuleLog, carId);
    }

    private void generateOverlayDetail(ClientOrderPackageLog pack, ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        ArrayList<ClientFunctionOverlay> list = new ArrayList<>();
        //计算生效时间和过期时间
        Date firstValidDate = DateUtils.getCurrentDayHour();
        Date validDate = DateUtils.getCurrentDayHour();
        Date expireDate = null;
        if (ValidTypeConstant.NEXT_MONTH.compareTo(functionRuleLog.getValidType()) == 0) {
            validDate = DateUtils.getNextMonthZeroTime(carId, validDate);
        }
        if (YseOrNoConstant.YES.compareTo(functionRuleLog.getCalculateByMonth()) == 0 &&
                ValidDurationUnitConstant.DAY.compareTo(functionRuleLog.getValidDurationUnit()) != 0) {
            Integer month = functionRuleLog.getValidDurationUnit().compareTo(ValidDurationUnitConstant.MONTH) == 0 ?
                    functionRuleLog.getValidDuration() : functionRuleLog.getValidDuration() * 12;
            Integer currentMonth = new Integer(0);
            if (ValidTypeConstant.CURRENT_MONTH.compareTo(functionRuleLog.getValidType()) == 0) {
                currentMonth += month + 1;
            } else {
                currentMonth = month;
            }
            for (int i = 0; i < currentMonth; i++) {
                if (i == currentMonth - 1 && ValidTypeConstant.CURRENT_MONTH.compareTo(functionRuleLog.getValidType()) == 0) {
                    //expireDate = DateUtils.currentLastExpireTime(firstValidDate,carId,month);
                    expireDate = DateUtil.offset(firstValidDate, DateField.MONTH, month);
                } else if (i == 0 && ValidTypeConstant.CURRENT_MONTH.compareTo(functionRuleLog.getValidType()) == 0) {
                    expireDate = DateUtils.getNextMonthZeroTime(carId, firstValidDate);
                } else {
                    expireDate = DateUtils.currentExpireToNextMonthZeroTime(carId, validDate);
                }
                ClientFunctionOverlay overlay = buildFunctionOverlay(carId, functionRuleLog, pack, validDate, expireDate);
                list.add(overlay);
                validDate = expireDate;
            }
        } else {
            expireDate = DateUtils.calculateExpireTime(functionRuleLog.getValidDurationUnit(), functionRuleLog.getValidDuration(), validDate);
            ClientFunctionOverlay overlay = buildFunctionOverlay(carId, functionRuleLog, pack, validDate, expireDate);
            list.add(overlay);
        }
        functionOverlayService.saveBatch(list);
    }

    public ClientFunctionOverlay buildFunctionOverlay(Long carId, ClientOrderPackageFunctionRuleLog functionRuleLog, ClientOrderPackageLog pack, Date validDate, Date expireDate) {
        return ClientFunctionOverlay.builder()
                .carId(carId)
                .funcId(functionRuleLog.getFuncId())
                .voiceTotalTime(functionRuleLog.getParam().compareTo(999999) == 0 ? 0 : Long.valueOf(functionRuleLog.getParam()) * 1000 * 60)
                .voiceUsedTime(0L)
                .voicePackType(YseOrNoConstant.YES.compareTo(functionRuleLog.getCalculateByMonth()) == 0 ?
                        VoicePackTypeConstant.MEMBER : VoicePackTypeConstant.SUPERPOSITION_PACKAGE)
                .unlimited(functionRuleLog.getParam().compareTo(999999) == 0 ? YseOrNoConstant.YES : YseOrNoConstant.NO)
                .validTime(validDate)
                .expireTime(functionRuleLog.getValidDuration().compareTo(999999) == 0 ? DateUtil.parse("2099-01-01 00:00:00") : expireDate)
                .build();
    }
}
