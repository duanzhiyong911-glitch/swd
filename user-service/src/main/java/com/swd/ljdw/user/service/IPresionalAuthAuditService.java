package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.pojo.profit.RealNameAuthDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit.PresionalAuthAudit;
import com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit.PresionalAuthAuditEditReq;

/**
 * @Description: 个人实名审核
 * @Author: ZhangQin
 * @Date:   2023-10-10
 * @Version: V1.0
 */
public interface IPresionalAuthAuditService extends IService<PresionalAuthAudit> {

    /**
     * 个人实名审核新增记录
     * @param realNameAuthDTO
     * @return
     */
    int insert(RealNameAuthDTO realNameAuthDTO);

    int update(PresionalAuthAuditEditReq req);

    /**
     * DTO转换成实名审核PO
     * @param realNameAuthDTO
     * @return
     */
    PresionalAuthAudit convert2AuditPO(RealNameAuthDTO realNameAuthDTO);
}
