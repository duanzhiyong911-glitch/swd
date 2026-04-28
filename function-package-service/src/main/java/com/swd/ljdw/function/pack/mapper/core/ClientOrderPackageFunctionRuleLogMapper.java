package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;

import java.util.List;

/**
 * @ClassName ClientFunctionRuleLogDao
 * @Author wuyz
 * @Date 2023/4/6 14:03
 **/
public interface ClientOrderPackageFunctionRuleLogMapper extends BaseMapper<ClientOrderPackageFunctionRuleLog> {

    /**
     * 通过套餐规则获取套餐规则日志
     * @param packId
     * @return
     */
    List<ClientOrderPackageFunctionRuleLog> generateFunctionRuleLog(Long packId);
}
