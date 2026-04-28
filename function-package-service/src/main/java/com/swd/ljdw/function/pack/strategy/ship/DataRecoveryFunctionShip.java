package com.swd.ljdw.function.pack.strategy.ship;

import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.service.feign.VoiceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Description 数据恢复功能发货
 * @Author ZCone
 * @Since 2023/6/15 15:28
 */
@Slf4j
@Component
public class DataRecoveryFunctionShip implements Ship {

    @Autowired
    private VoiceService voiceService;

    @Override
    public void ship(ClientOrderPackageLog pack, ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        log.info("数据恢复功能开始发货,packId={},carId={}", pack.getPackId(), carId);
        voiceService.updateDeleted(carId, 0);
    }

}
