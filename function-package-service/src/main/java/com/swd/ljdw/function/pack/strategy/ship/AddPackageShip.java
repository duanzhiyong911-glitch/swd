package com.swd.ljdw.function.pack.strategy.ship;

import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionLevel;
import com.swd.ljdw.function.pack.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.function.pack.service.feign.ClientUserRelateService;
import com.swd.ljdw.function.pack.service.FunctionLevelService;
import com.swd.ljdw.function.pack.service.FunctionService;
import com.swd.ljdw.function.pack.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;

/**
 * @author yanzu
 * @description 增加型发货
 * @create 2023-08-09 20:10
 **/
@Slf4j
@Component
public class AddPackageShip implements Ship {

    @Autowired
    private FunctionService functionService;

//    @Autowired
//    private ClientFriendsInviteServiceImpl clientFriendsInviteService;

    @Autowired
    private ClientUserRelateService clientUserRelateService;

    @Autowired
    private FunctionLevelService functionLevelService;

    @Override
    public void ship(ClientOrderPackageLog pack, ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        log.info("增加型开始发货,packId={},carId={}", pack.getPackId(), carId);
        //绑定车辆和功能
        functionService.bindCarAndFunction(functionRuleLog, carId);
        //生成服务增加型详情
        generateAddDetail(functionRuleLog, carId);

        ClientUserRelate clientUserRelate = clientUserRelateService.selectByCarId(carId);
        Long userId = clientUserRelate.getUserId();
//        // 增加好友位，判断好友数量是否大于好友位
//        boolean res = clientFriendsInviteService.checkExceedFriendNumber(userId,false);
//        if (!res){
//            clientFriendsInviteService.updateUserRelateStatusToAvailable(userId);
//        }
        log.info("增加型发货结束,packId={},carId={}", pack.getPackId(), carId);
    }

    private void generateAddDetail(ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        Date date = DateUtils.getCurrentDayHour();
        Long funcId = functionRuleLog.getFuncId();
        Integer validDuration = functionRuleLog.getValidDuration();
        Integer validDurationUnit = functionRuleLog.getValidDurationUnit();
        Date validDate = null;
        Date expireDate = null;
        //永久
        if (Objects.isNull(validDuration) && Objects.isNull(validDurationUnit)) {
            validDate = date;
            expireDate = DateUtil.parse("2099-01-01 00:00:00");
        }
        ClientFunctionLevel clientFunctionLevel = buildFunctionLevel(carId, funcId, functionRuleLog, validDate, expireDate);
        functionLevelService.save(clientFunctionLevel);
    }

    private ClientFunctionLevel buildFunctionLevel(Long carId, Long funcId, ClientOrderPackageFunctionRuleLog functionRuleLog, Date validDate, Date expireDate) {
        return ClientFunctionLevel.builder()
                .carId(carId)
                .funcId(funcId)
                .validTime(validDate)
                .expireTime(expireDate)
                .param(functionRuleLog.getParam())
                .build();
    }
}
