package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.OrderFunctionPackageLogVO;
import com.swd.ljdw.function.pack.mapper.core.ClientOrderPackageLogMapper;
import com.swd.ljdw.function.pack.service.ClientOrderPackageLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName ClientCustomPackageLogServiceImpl
 * @Author wuyz
 * @Date 2023/4/6 16:11
 **/
@Service
public class ClientOrderPackageLogServiceImpl extends ServiceImpl<ClientOrderPackageLogMapper, ClientOrderPackageLog> implements ClientOrderPackageLogService {

    @Autowired
    private ClientOrderPackageLogMapper clientOrderPackageLogMapper;

    @Override
    public OrderFunctionPackageLogVO detail(Long packLogId) {
        return clientOrderPackageLogMapper.selectCustomPackageAndFunctionRuleByPackLogId(packLogId);
    }
}
