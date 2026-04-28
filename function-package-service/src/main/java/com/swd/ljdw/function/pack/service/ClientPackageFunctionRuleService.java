package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.PackageFunctionRuleVO;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientPackageFunctionRule;

import java.util.List;

/**
 * <p>
 * C端-功能规则表 服务类
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
public interface ClientPackageFunctionRuleService extends IService<ClientPackageFunctionRule> {

    List<PackageFunctionRuleVO> selectRuleList(Long packId);
}
