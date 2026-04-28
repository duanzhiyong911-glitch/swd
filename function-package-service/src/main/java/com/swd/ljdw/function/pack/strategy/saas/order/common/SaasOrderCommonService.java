package com.swd.ljdw.function.pack.strategy.saas.order.common;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionRelationDTO;
import com.swd.ljdw.function.pack.entity.dto.order.BasePayOrderDTO;
import com.swd.ljdw.function.pack.entity.po.SaasCarBatchProcess;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.Version;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author zcone
 */
public interface SaasOrderCommonService {

    /**
     * 初始化订单
     * @param payOrderDTO 订单入参
     * @param tokenUser 登录用户
     * @param version 版本
     * @return SaasOrder
     */
    SaasOrder initOrder(BasePayOrderDTO payOrderDTO, TokenUser tokenUser, Version version);

    /**
     * 添加订单关联车辆批次
     * @param versionAgentPrice 版本周期价格
     * @param importProcessList 订单导入车辆批次
     * @param iccIdAndCardFeeMap iccid和卡费用map
     */
    void createOrderCarBatch(BigDecimal versionAgentPrice, List<SaasCarBatchProcess> importProcessList, Map<String, BigDecimal> iccIdAndCardFeeMap);

    /**
     * 记录订单关联版本日志
     * @param versionRelationDTO 版本关联入参
     * @param orderId 订单id
     */
    void saveOrderVersionLog(VersionRelationDTO versionRelationDTO, Long orderId);

    /**
     * 记录版本代理日志
     * @param versionRelationDTO 版本关联入参
     * @param saasOrder 订单
     */
    void saveVersionAgentConfigLog(VersionRelationDTO versionRelationDTO, SaasOrder saasOrder);

    boolean cancelOrder(SaasOrder saasOrder);
}
