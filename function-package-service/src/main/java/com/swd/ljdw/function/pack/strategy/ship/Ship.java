package com.swd.ljdw.function.pack.strategy.ship;

import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;

/**
 * @ClassName Ship
 * @Author wuyz
 * @Date 2022/11/25 11:14
 **/
public interface Ship {

    public void ship(ClientOrderPackageLog pack, ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId);
}
