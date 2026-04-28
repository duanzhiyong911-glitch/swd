package com.swd.ljdw.function.pack.strategy.saas.order.common;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.IsShipConstant;
import com.swd.ljdw.function.pack.constant.VersionAgentConfigConstant;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseBaseDTO;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionRelationDTO;
import com.swd.ljdw.function.pack.entity.dto.order.BasePayOrderDTO;
import com.swd.ljdw.function.pack.entity.po.*;
import com.swd.ljdw.function.pack.mapper.core.SaasOrderCarBatchMapper;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.EnterpriseService;
import com.swd.ljdw.function.pack.service.feign.SaasCarImportProcessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Service
public class SaasOrderCommonServiceImpl implements SaasOrderCommonService {

    @Autowired
    private VersionAgentConfigService versionAgentConfigService;
    @Autowired
    private VersionAgentConfigDetailService versionAgentConfigDetailService;
    @Autowired
    private SaasOrderService saasOrderService;
    @Autowired
    private SaasOrderCarBatchService saasOrderCarBatchService;
    @Autowired
    private SaasOrderVersionLogService saasOrderVersionLogService;
    @Autowired
    private VersionAgentConfigLogService versionAgentConfigLogService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private SaasCarImportProcessService saasCarImportProcessService;
    @Autowired
    private SaasOrderCarBatchMapper saasOrderCarBatchMapper;

    @Override
    public SaasOrder initOrder(BasePayOrderDTO payOrderDTO, TokenUser tokenUser, Version version) {
        EnterpriseBaseDTO entAndParentEnt = getEntAndParentEnt(tokenUser.getEntId());
        String busTradeNo = generateBusTradeNo(payOrderDTO.getOperateType());

        SaasOrder saasOrder = new SaasOrder();
        saasOrder.setBusTradeNo(busTradeNo);
        saasOrder.setCarBatchId(payOrderDTO.getCarBatchId());
        saasOrder.setPayUserId(tokenUser.getEntId());
        saasOrder.setPayUserName(tokenUser.getUserName());
        saasOrder.setPayParentId(entAndParentEnt.getEntId());
        saasOrder.setPayParentName(entAndParentEnt.getEntName());
        saasOrder.setPayObject(tokenUser.getUserId());
        if (Objects.nonNull(version)) {
            saasOrder.setVersionId(version.getVersionId());
            saasOrder.setVersionName(version.getVersionName());
        }
        saasOrder.setAmount(new BigDecimal(payOrderDTO.getAmount()));
        saasOrder.setStatus(SaasOrderConstant.OrderStatus.WAITING.getOrderStatus());
        saasOrder.setIsShip(IsShipConstant.NOT_SHIP);
        saasOrder.setIsReship(YseOrNoConstant.NO);
        saasOrder.setOperateType(payOrderDTO.getOperateType());
        saasOrder.setRemark(payOrderDTO.getRemark());
        saasOrder.setPayType(payOrderDTO.getPayType());
        saasOrder.setTargetEntId(payOrderDTO.getEntId());
        EnterpriseDTO enterpriseDTO = enterpriseService.getByEntId(payOrderDTO.getEntId());
        saasOrder.setTargetEntName(enterpriseDTO == null ? "-" : enterpriseDTO.getEntName());
        saasOrderService.save(saasOrder);
        return saasOrder;
    }

    private EnterpriseBaseDTO getEntAndParentEnt(Long entId) {
        EnterpriseBaseDTO baseDTO = new EnterpriseBaseDTO();
        EnterpriseDTO selfEnt = enterpriseService.getByEntId(entId);
        if (Objects.equals(selfEnt.getParentId(), VersionAgentConfigConstant.ADMIN_AGENT_CONFIG_PARENT_ENT_ID)) {
            baseDTO.setEntId(selfEnt.getEntId());
            baseDTO.setEntName(selfEnt.getEntName());
            baseDTO.setEntParentId(selfEnt.getEntId());
            baseDTO.setEntParentName(selfEnt.getEntName());
        } else {
            EnterpriseDTO parentEnt = enterpriseService.getByEntId(selfEnt.getParentId());
            baseDTO.setEntId(selfEnt.getEntId());
            baseDTO.setEntName(selfEnt.getEntName());
            baseDTO.setEntParentId(parentEnt.getEntId());
            baseDTO.setEntParentName(parentEnt.getEntName());
        }
        return baseDTO;
    }

    /**
     * 操作类型对应生成订单号
     * 1.设备导入：IS+年月日时分秒+4位随机数
     * 2.版本续订：RC+年月日时分秒+4位随机数
     * 3.版本续订（含SIM卡续费）：RS+年月日时分秒+4位随机数
     * 4.版本升级：UG+年月日时分秒+4位随机数
     * 5.SIM卡续费：RM+年月日时分秒+4位随机数
     */
    private String generateBusTradeNo(Integer operateType) {
        String nowTime = DateTimeUtil.getNowTimeFormat(DatePattern.PURE_DATETIME_PATTERN);
        int random = (int) ((Math.random() * 9 + 1) * 1000);
        return SaasOrderConstant.OperateType.getRefByType(operateType) + nowTime + random;
    }

    @Override
    public void createOrderCarBatch(BigDecimal versionAgentPrice, List<SaasCarBatchProcess> carBatchProcessList,
                                    Map<String, BigDecimal> iccIdAndCardFeeMap) {
        List<SaasOrderCarBatch> list = new ArrayList<>();
        // carBatchProcessList 5000条数据，需要做批量插入
        // car_batch_id, Imei, MachineName, Amount, iccId, IccidRenewAmount
        for (SaasCarBatchProcess carBatchProcess : carBatchProcessList) {
            SaasOrderCarBatch carBatch = new SaasOrderCarBatch();
            carBatch.setId(IdUtil.getSnowflakeNextId());
            carBatch.setCarBatchId(carBatchProcess.getCarBatchId());
            carBatch.setImei(carBatchProcess.getImei());
            if (Objects.nonNull(carBatchProcess.getMachineName())) {
                carBatch.setMachineName(carBatchProcess.getMachineName());
            }
            carBatch.setAmount(versionAgentPrice);
            String iccId = carBatchProcess.getIccid();
            if (Objects.nonNull(iccId)) {
                carBatch.setIccid(iccId);
                if (CollUtil.isNotEmpty(iccIdAndCardFeeMap)) {
                    carBatch.setIccidRenewAmount(iccIdAndCardFeeMap.get(iccId));
                }
            }
            Date utcDate = DateTimeUtil.getUTCDate();
            carBatch.setCreateTime(utcDate);
            carBatch.setUpdateTime(utcDate);
            list.add(carBatch);
        }
        List<List<SaasOrderCarBatch>> partition = Lists.partition(list, BatchLimitConstant.MAX_COUNT_1000);
        for (List<SaasOrderCarBatch> orderCarBatches : partition) {
            saasOrderCarBatchMapper.insertBatch(orderCarBatches);
        }
//        saasOrderCarBatchService.saveBatch(list);
    }

    @Override
    public void saveOrderVersionLog(VersionRelationDTO relationDTO, Long orderId) {
        // 添加订单版本日志
        Long orderVersionLogId = saasOrderVersionLogService.saveVersionLog(relationDTO);
        // 添加订单版本功能规则日志
//        saasOrderVersionFunctionRuleLogService.saveVersionRuleLog(relationDTO.getVersion().getVersionId(), orderVersionLogId);
        // 更新订单信息
        updateOrderVersionLog(orderId, orderVersionLogId);
    }

    private void updateOrderVersionLog(Long orderId, Long orderVersionLogId) {
        LambdaUpdateWrapper<SaasOrder> update = Wrappers.lambdaUpdate(SaasOrder.class)
                .set(SaasOrder::getOrderVersionLogId, orderVersionLogId)
                .eq(SaasOrder::getOrderId, orderId);
        saasOrderService.update(update);
    }

    @Override
    public void saveVersionAgentConfigLog(VersionRelationDTO versionRelationDTO, SaasOrder saasOrder) {
        Long payParentId = saasOrder.getPayParentId();
        List<EnterpriseDTO> enterpriseDTOList = enterpriseService.getParentEntListById(payParentId);
        // 跳过操作客户
        enterpriseDTOList = enterpriseDTOList.stream()
                .filter(ent -> !Objects.equals(payParentId, ent.getEntId()))
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(enterpriseDTOList)) {
            return;
        }
        List<VersionAgentConfigLog> list = new ArrayList<>();
        BigDecimal preEntAgentPrice = BigDecimal.ZERO;
        for (EnterpriseDTO enterpriseDTO : enterpriseDTOList) {
            LambdaQueryWrapper<VersionAgentConfig> agentConfigQuery = Wrappers.lambdaQuery(VersionAgentConfig.class)
                    .eq(VersionAgentConfig::getEntId, enterpriseDTO.getEntId())
                    .eq(VersionAgentConfig::getVersionId, saasOrder.getVersionId())
                    .eq(VersionAgentConfig::getDeleted, YseOrNoConstant.NO);
            VersionAgentConfig versionAgentConfig = versionAgentConfigService.getOne(agentConfigQuery);
            LambdaQueryWrapper<VersionAgentConfigDetail> agentConfigDetailQuery = Wrappers.lambdaQuery(VersionAgentConfigDetail.class)
                    .eq(VersionAgentConfigDetail::getVersionAgentConfigId, versionAgentConfig.getId())
                    .eq(VersionAgentConfigDetail::getPeriodId, versionRelationDTO.getVersionPeriod().getPeriodId());
            VersionAgentConfigDetail versionAgentConfigDetail = versionAgentConfigDetailService.getOne(agentConfigDetailQuery);
            BigDecimal currentEntAgentPrice = versionAgentConfigDetail.getAgentPrice();
            // 因经销商企业有无限深的层级，故取有存在差价的构成分账链路
            // 如1、2、3级存在差价，则到3级以下的层级的代理价均等于第3级
            if (Objects.equals(currentEntAgentPrice, preEntAgentPrice)) {
                continue;
            }
            preEntAgentPrice = currentEntAgentPrice;
            VersionAgentConfigLog versionAgentConfigLog = VersionAgentConfigLog.builder()
                    .orderId(saasOrder.getOrderId())
                    .entId(enterpriseDTO.getEntId())
                    .entLevel(enterpriseDTO.getEntLevel())
                    .versionAgentConfigId(versionAgentConfig.getId())
                    .versionAgentConfigDetailId(versionAgentConfigDetail.getId())
                    .agentPrice(currentEntAgentPrice)
                    .build();
            list.add(versionAgentConfigLog);
        }
        versionAgentConfigLogService.saveBatch(list);
        log.info("版本代理日志记录成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(SaasOrder saasOrder) {
        LambdaUpdateWrapper<SaasOrder> orderUpdate = new LambdaUpdateWrapper<>();
        orderUpdate.set(SaasOrder::getStatus, SaasOrderConstant.OrderStatus.CANCELED.getOrderStatus());
        orderUpdate.eq(SaasOrder::getOrderId, saasOrder.getOrderId());
        orderUpdate.eq(SaasOrder::getStatus, SaasOrderConstant.OrderStatus.WAITING.getOrderStatus());
        boolean update = saasOrderService.update(orderUpdate);
        if (update) {
            update = saasCarImportProcessService.deleteByCarBatchId(saasOrder.getCarBatchId(), saasOrder.getOperateType());
        }
        if (!update) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
        return update;
    }
}
