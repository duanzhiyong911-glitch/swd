package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.OrderFunctionPackageLogVO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @ClassName ClientCustomPackageLogDao
 * @Author wuyz
 * @Date 2023/4/6 16:12
 **/
@Mapper
public interface ClientOrderPackageLogMapper extends BaseMapper<ClientOrderPackageLog> {
    OrderFunctionPackageLogVO selectCustomPackageAndFunctionRuleByPackLogId(Long packLogId);
}
