package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.OrderFunctionPackageLogVO;

/**
 * @ClassName ClientCustomPackageLogService
 * @Author wuyz
 * @Date 2023/4/6 11:56
 **/
public interface ClientOrderPackageLogService extends IService<ClientOrderPackageLog> {

    OrderFunctionPackageLogVO detail(Long packLogId);
}
