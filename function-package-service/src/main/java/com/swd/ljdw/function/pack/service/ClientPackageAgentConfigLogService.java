package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfigLog;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;

/**
 * @ClassName ClientAgentConfigLogService
 * @Author wuyz
 * @Date 2023/4/17 16:16
 **/
public interface ClientPackageAgentConfigLogService extends IService<ClientPackageAgentConfigLog> {
    /**
     * 记录代理日志
     * @param clientOrder
     */
    void recordAgentLog(ClientOrder clientOrder);
}
