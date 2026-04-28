package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.PackageFunctionRuleVO;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientPackageFunctionRule;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * C端-功能规则表 Mapper 接口
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Mapper
public interface ClientPackageFunctionRuleMapper extends BaseMapper<ClientPackageFunctionRule> {

    List<PackageFunctionRuleVO> selectFuncRuleListByPackId(Long packId);
}
