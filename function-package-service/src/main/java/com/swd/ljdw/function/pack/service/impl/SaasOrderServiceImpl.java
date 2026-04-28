package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.feign.user.RemotePointCarService;
import com.swd.ljdw.api.pojo.function.pack.*;
import com.swd.ljdw.api.pojo.user.pointcar.RemotePointCardRespDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.function.pack.constant.PayTypeConstant;
import com.swd.ljdw.function.pack.constant.SaasPayConstant;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.convertor.SaasOrderCarBatchConverter;
import com.swd.ljdw.function.pack.entity.dto.feign.CardFeeVO;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionRelationDTO;
import com.swd.ljdw.function.pack.entity.dto.order.BasePayOrderDTO;
import com.swd.ljdw.function.pack.entity.dto.order.SaasOrderCalcAmountDTO;
import com.swd.ljdw.function.pack.entity.dto.order.SaasOrderListQueryDTO;
import com.swd.ljdw.function.pack.entity.dto.order.SaasOrderPreviewDTO;
import com.swd.ljdw.function.pack.entity.po.*;
import com.swd.ljdw.function.pack.entity.vo.order.*;
import com.swd.ljdw.function.pack.mapper.core.SaasOrderMapper;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.feign.SaasCarImportProcessService;
import com.swd.ljdw.function.pack.service.feign.SimCardsService;
import com.swd.ljdw.function.pack.strategy.saas.order.SaasOrderCancalFactory;
import com.swd.ljdw.function.pack.strategy.saas.order.SaasOrderStrategy;
import com.swd.ljdw.function.pack.strategy.saas.order.SaasOrderStrategyFactory;
import com.swd.ljdw.function.pack.strategy.saas.order.SassOrderCancalService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import com.swd.ljdw.function.pack.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Service
public class SaasOrderServiceImpl extends ServiceImpl<SaasOrderMapper, SaasOrder> implements SaasOrderService {

    @Autowired
    private SaasOrderMapper saasOrderMapper;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private VersionService versionService;
    @Autowired
    private VersionPeriodService versionPeriodService;
    @Autowired
    private VersionAgentConfigService versionAgentConfigService;
    @Autowired
    private VersionAgentConfigDetailService versionAgentConfigDetailService;
    @Autowired
    private SaasCarImportProcessService saasCarImportProcessService;
    @Autowired
    private CarService carService;
    @Autowired
    private SimCardsService simCardsService;
    @Autowired
    private SaasOrderCarBatchService saasOrderCarBatchService;
    @Autowired
    private RemotePointCarService pointCarService;
    @Autowired
    private SaasOrderCancalFactory saasOrderCancalFactory;
    
    @Autowired
    private RedisService redisService;
    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public BasePayOrderVO generatePayOrders(BasePayOrderDTO payOrderDTO, TokenUser tokenUser) {
        VersionRelationDTO versionRelationDTO = null;
        List<SaasCarBatchProcess> importProcessList = new ArrayList<>();
        // SIM卡续费不需要校验版本，直接按操作类型创建订单
        if (Objects.equals(payOrderDTO.getOperateType(), SaasOrderConstant.OperateType.SIM_CARD_RENEW.getOperateType())) {
            SaasCarBatchProcess importProcess = new SaasCarBatchProcess();
            importProcess.setCarBatchId(IdUtil.getSnowflakeNextId());
            importProcess.setImei(payOrderDTO.getImei());
            importProcess.setIccid(payOrderDTO.getIccid());
            importProcessList.add(importProcess);
        } else {
            // 查询车辆导入批次信息
            Long carBatchId = payOrderDTO.getCarBatchId();
            importProcessList = saasCarImportProcessService.getByCarBatchId(carBatchId, payOrderDTO.getOperateType());
            if (CollUtil.isEmpty(importProcessList)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            // 校验订单和价格
            versionRelationDTO = verifyEnableAndPrice(payOrderDTO, importProcessList, tokenUser);
        }
        // 按不同操作类型创建订单
        SaasOrderStrategy orderStrategy = SaasOrderStrategyFactory.getSaasOrderStrategy(payOrderDTO.getOperateType());
        BasePayOrderVO order = orderStrategy.createOrder(payOrderDTO, versionRelationDTO, tokenUser, importProcessList);
        if (versionRelationDTO != null && versionRelationDTO.getVersionPeriod() != null) {
            order.setLifetime(versionRelationDTO.getVersionPeriod().getLifetime());
        }
        order.setRemark(payOrderDTO.getRemark());
        return order;
    }

    public VersionRelationDTO verifyEnableAndPrice(BasePayOrderDTO payOrderDTO, List<SaasCarBatchProcess> importProcessList, TokenUser tokenUser) {
        Version version = versionService.getById(payOrderDTO.getVersionId());
        if (Objects.isNull(version)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (!Objects.equals(version.getOnSale(), YesOrNoConstant.YES)) {
            throw new BaseException(DetailedErrorType.PRODUCT_NOT_ON_SALE);
        }
        // 点卡支付
        boolean useUserPoint = PayTypeConstant.USER_POINT.equals(payOrderDTO.getPayType())
                && (payOrderDTO.getOperateType().equals(SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType())
                || payOrderDTO.getOperateType().equals(SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType())
                || payOrderDTO.getOperateType().equals(SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType()));
        
        // 获取版本价格控制信息
        LambdaQueryWrapper<VersionPeriod> versionPeriodQuery = new LambdaQueryWrapper<>();
        versionPeriodQuery.eq(VersionPeriod::getVersionId, payOrderDTO.getVersionId());
        versionPeriodQuery.eq(VersionPeriod::getPeriodId, payOrderDTO.getPeriodId());
        VersionPeriod versionPeriod = versionPeriodService.getOne(versionPeriodQuery);
        if (Objects.isNull(versionPeriod)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        
        // 批次设备数量
        int deviceCount = importProcessList.size();
        // 点卡支付，需要修改版本金额和订单金额
        if (useUserPoint) {
            boolean isFree = VersionConstant.VersionType.FREE.equals(version.getVersionType())
                    || (RoleConstant.Role.TOB_SWD_SUPER_ADMIN.getRoleId().equals(tokenUser.getRoleId()) && payOrderDTO.getPayType().equals(PayTypeConstant.FREE));
            // 非免费版，需要校验点卡余额
            if (!isFree) {
                this.checkPointCard(payOrderDTO, versionPeriod.getLifetime(), deviceCount, tokenUser);
            }
            BigDecimal perPrice = isFree ? BigDecimal.ZERO : BigDecimal.ONE;
            payOrderDTO.setAmount(isFree ? "0" : String.valueOf(deviceCount));
            versionPeriod.setGuidingPrice(perPrice);
            versionPeriod.setPrimePrice(perPrice);
            
            // 点卡支付，直接赋值即可
            VersionAgentConfigDetail versionAgentConfigDetail = new VersionAgentConfigDetail();
            versionAgentConfigDetail.setVersionAgentConfigId(payOrderDTO.getAgentConfigId());
            versionAgentConfigDetail.setPeriodId(payOrderDTO.getPeriodId());
            versionAgentConfigDetail.setAgentPrice(perPrice);
            VersionAgentConfig versionAgentConfig = new VersionAgentConfig();
            versionAgentConfig.setVersionId(payOrderDTO.getVersionId());
            versionAgentConfig.setId(payOrderDTO.getAgentConfigId());
            return VersionRelationDTO.builder()
                    .version(version)
                    .versionPeriod(versionPeriod)
                    .versionAgentConfig(versionAgentConfig)
                    .versionAgentConfigDetail(versionAgentConfigDetail)
                    .build();
        }
        
        // 付费版需要查看代理价格
        LambdaQueryWrapper<VersionAgentConfig> agentConfigQuery = new LambdaQueryWrapper<>();
        agentConfigQuery.eq(payOrderDTO.getAgentConfigId() != null, VersionAgentConfig::getId, payOrderDTO.getAgentConfigId());
        agentConfigQuery.eq(VersionAgentConfig::getVersionId, payOrderDTO.getVersionId());
        VersionAgentConfig versionAgentConfig = versionAgentConfigService.getOne(agentConfigQuery);
        if (Objects.isNull(versionAgentConfig)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        LambdaQueryWrapper<VersionAgentConfigDetail> agentConfigDetailQuery = new LambdaQueryWrapper<>();
        agentConfigDetailQuery.eq(VersionAgentConfigDetail::getVersionAgentConfigId, payOrderDTO.getAgentConfigId());
        agentConfigDetailQuery.eq(VersionAgentConfigDetail::getPeriodId, payOrderDTO.getPeriodId());
        VersionAgentConfigDetail versionAgentConfigDetail = versionAgentConfigDetailService.getOne(agentConfigDetailQuery);
        if (Objects.isNull(versionAgentConfigDetail)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        if (version.getVersionType().equals(VersionConstant.VersionType.CHARGE) &&
                PayTypeConstant.FREE.equals(payOrderDTO.getPayType())){
            // 付费版本 免支付，只有swd超管才能使用
            if (!RoleConstant.Role.TOB_SWD_SUPER_ADMIN.getRoleId().equals(tokenUser.getRoleId())){
                throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
            } else {
                return VersionRelationDTO.builder()
                        .version(version)
                        .versionPeriod(versionPeriod)
                        .versionAgentConfig(versionAgentConfig)
                        .versionAgentConfigDetail(versionAgentConfigDetail)
                        .build();
            }
        }
        // 校验订单金额
        BigDecimal orderTotalAmount = BigDecimal.ZERO;
        BigDecimal agentPrice = versionAgentConfigDetail.getAgentPrice();
        BigDecimal renewVersionAmount = agentPrice.multiply(new BigDecimal(deviceCount));
        orderTotalAmount = orderTotalAmount.add(renewVersionAmount);
        // 同时续费SIM卡，计算卡费用
        if (Objects.equals(payOrderDTO.getRenewSimCard(), YesOrNoConstant.YES)) {
            List<String> imeiList = importProcessList.stream().map(SaasCarBatchProcess::getImei).collect(Collectors.toList());
            List<CarDto> carDtoList = carService.getByImeis(imeiList);
            List<String> iccIdList = carDtoList.stream().map(CarDto::getIccid).filter(Objects::nonNull).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(iccIdList)) {
                // 调用cmp卡平台计算卡费用接口
                List<CardFeeVO> cardFeeVOS = simCardsService.calcCardFee(iccIdList);
                BigDecimal renewCardAmount = cardFeeVOS.stream().map(CardFeeVO::getCardFee).reduce(BigDecimal.ZERO, BigDecimal::add);
                orderTotalAmount = orderTotalAmount.add(renewCardAmount);
            }
        }
        
        // 非点数扣减类型的订单金额和版本金额校验一致，是点数扣减类型的，直接给订单金额赋值为成功导入的数量
        if (!Objects.equals(String.valueOf(orderTotalAmount), payOrderDTO.getAmount())) {
            throw new BaseException(DetailedErrorType.PRICE_ERROR);
        }
        return VersionRelationDTO.builder()
                .version(version)
                .versionPeriod(versionPeriod)
                .versionAgentConfig(versionAgentConfig)
                .versionAgentConfigDetail(versionAgentConfigDetail)
                .build();
    }
    
    /**
     * 校验点卡是否足够
     *
     * @param payOrderDTO
     * @param lifeTime
     * @param deviceCount
     * @param tokenUser
     */
    private void checkPointCard(BasePayOrderDTO payOrderDTO, int lifeTime, int deviceCount, TokenUser tokenUser) {
        if (!PayTypeConstant.PayTypeEnum.USER_POINT.getPayType().equals(payOrderDTO.getPayType())) {
            return;
        }
        RemotePointCardRespDto pointCard = pointCarService.getPointCardByEntId(tokenUser.getEntId()).getData();
        if (pointCard == null) {
            throw new BaseException(ErrorTranslateCode.POINT_CAR_BALANCE_ERROR);
        }
        // 是否终生卡
        boolean isLife = lifeTime == 1;
        int point = 0;
        // 导入和升级需要使用导入点
        if (SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType().equals(payOrderDTO.getOperateType())
        || SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType().equals(payOrderDTO.getOperateType())) {
            point = isLife ? pointCard.getLifeImportCount() : pointCard.getAnnualImportCount();
        } else if (SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType().equals(payOrderDTO.getOperateType())) {
            point = isLife ? pointCard.getLifeRenewCardCount() : pointCard.getAnnualRenewCardCount();
        }
        if (point < deviceCount) {
            throw new BaseException(ErrorTranslateCode.POINT_CAR_BALANCE_ERROR);
        }
    }
    
    @Override
    public void updateOrderStatus(Long orderId, Integer status, Integer isShip) {
        LambdaUpdateWrapper<SaasOrder> update = new LambdaUpdateWrapper<>();
        update.set(SaasOrder::getStatus, status);
        if (Objects.nonNull(isShip)) {
            update.set(SaasOrder::getIsShip, isShip);
        }
        update.eq(SaasOrder::getOrderId, orderId);
        this.update(update);
    }

    @Override
    public void updateReShip(Long orderId) {
        LambdaUpdateWrapper<SaasOrder> update = Wrappers.lambdaUpdate(SaasOrder.class)
                .set(SaasOrder::getIsReship, YseOrNoConstant.YES)
                .eq(SaasOrder::getOrderId, orderId);
        this.update(update);
    }

    @Override
    public SaasOrderPreviewVO orderPreview(SaasOrderPreviewDTO orderPreviewDTO) {
        // 查询车辆导入批次信息
        Long carBatchId = orderPreviewDTO.getCarBatchId();
        List<SaasCarBatchProcess> importProcessList = saasCarImportProcessService.getByCarBatchId(carBatchId, orderPreviewDTO.getOperateType());
        List<String> imeiList = importProcessList.stream().map(SaasCarBatchProcess::getImei).collect(Collectors.toList());
        // 订单总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        // 购买版本金额=版本周期代理价*设备数
        BigDecimal versionAmount = orderPreviewDTO.getAgentPrice().multiply(new BigDecimal(imeiList.size()));
        totalAmount = totalAmount.add(versionAmount);
        List<CarDto> carDtoList = carService.getByImeis(imeiList);
        List<String> iccIdList = new ArrayList<>();
        Map<String, String> imeiAndIccIdMap = new HashMap<>();
        for (CarDto carDto : carDtoList) {
            String iccId = carDto.getIccid();
            if (Objects.isNull(iccId)) {
                continue;
            }
            iccIdList.add(iccId);
            imeiAndIccIdMap.put(carDto.getImei(), iccId);
        }
        Map<String, BigDecimal> iccIdAndCardFeeMap = new HashMap<>();
        if (Objects.equals(orderPreviewDTO.getRenewSimCard(), YesOrNoConstant.YES)) {
            List<CardFeeVO> cardFeeVOS = simCardsService.calcCardFee(iccIdList);
            // sim卡续费金额
            BigDecimal renewSimCardAmount = BigDecimal.ZERO;
            for (CardFeeVO cardFeeVO : cardFeeVOS) {
                renewSimCardAmount = renewSimCardAmount.add(cardFeeVO.getCardFee());
                iccIdAndCardFeeMap.put(cardFeeVO.getIccId(), cardFeeVO.getCardFee());
            }
            totalAmount = totalAmount.add(renewSimCardAmount);
        }
        List<SaasOrderPreviewCarVO> previewCarVOList = new ArrayList<>();
        for (SaasCarBatchProcess importProcess : importProcessList) {
            SaasOrderPreviewCarVO previewCarVO = new SaasOrderPreviewCarVO();
            String imei = importProcess.getImei();
            previewCarVO.setImei(imei);
            previewCarVO.setMachineName(importProcess.getMachineName());
            previewCarVO.setAgentPrice(orderPreviewDTO.getAgentPrice());
            String iccId = imeiAndIccIdMap.get(imei);
            previewCarVO.setIccid(iccId);
            previewCarVO.setSimCardRenewAmount(iccIdAndCardFeeMap.get(iccId));
            previewCarVOList.add(previewCarVO);
        }
        SaasOrderPreviewVO orderPreviewVO = new SaasOrderPreviewVO();
        orderPreviewVO.setTotalAmount(totalAmount);
        orderPreviewVO.setPreviewCarList(previewCarVOList);
        return orderPreviewVO;
    }

    @Override
    public SaasOrderCalcAmountVO calcOrderTotalAmount(SaasOrderCalcAmountDTO orderCalcAmountDTO) {
        // 查询车辆导入批次信息
        Long carBatchId = orderCalcAmountDTO.getCarBatchId();
        List<SaasCarBatchProcess> importProcessList = saasCarImportProcessService.getByCarBatchId(carBatchId, orderCalcAmountDTO.getOperateType());
        List<String> imeiList = importProcessList.stream().map(SaasCarBatchProcess::getImei).collect(Collectors.toList());
        // 订单总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        // sim卡续费金额
        BigDecimal renewSimCardAmount = BigDecimal.ZERO;
        // 购买版本金额=版本周期代理价*设备数
        BigDecimal versionAmount = orderCalcAmountDTO.getAgentPrice().multiply(new BigDecimal(imeiList.size()));
        totalAmount = totalAmount.add(versionAmount);
        List<CarDto> carDtoList = carService.getByImeis(imeiList);
        List<String> iccIdList = carDtoList.stream().map(CarDto::getIccid).filter(Objects::nonNull).collect(Collectors.toList());
        if (Objects.equals(orderCalcAmountDTO.getRenewSimCard(), YesOrNoConstant.YES)) {
            List<CardFeeVO> cardFeeVOS = simCardsService.calcCardFee(iccIdList);
            renewSimCardAmount = cardFeeVOS.stream().map(CardFeeVO::getCardFee).reduce(BigDecimal.ZERO, BigDecimal::add);
            totalAmount = totalAmount.add(renewSimCardAmount);
        }
        SaasOrderCalcAmountVO orderCalcAmountVO = new SaasOrderCalcAmountVO();
        orderCalcAmountVO.setTotalAmount(totalAmount);
        orderCalcAmountVO.setRenewSimCardAmount(renewSimCardAmount);
        return orderCalcAmountVO;
    }

    @Override
    public SaasSimCardCalcAmountVO calcSimCardAmount(Long carBatchId, Integer operateType) {
        // 查询车辆导入批次信息
        List<SaasCarBatchProcess> importProcessList = saasCarImportProcessService.getByCarBatchId(carBatchId, operateType);
        List<String> imeiList = importProcessList.stream().map(SaasCarBatchProcess::getImei).collect(Collectors.toList());
        List<CarDto> carDtoList = carService.getByImeis(imeiList);
        List<String> iccIdList = carDtoList.stream().map(CarDto::getIccid).filter(Objects::nonNull).collect(Collectors.toList());
        List<CardFeeVO> cardFeeVOS = simCardsService.calcCardFee(iccIdList);
        // sim卡续费金额
        BigDecimal renewSimCardAmount = cardFeeVOS.stream().map(CardFeeVO::getCardFee).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new SaasSimCardCalcAmountVO(renewSimCardAmount);
    }

    @Override
    public IPage<SaasOrderListVO> getList(SaasOrderListQueryDTO queryDTO) {
        Page<SaasOrderListVO> page = new Page<>(queryDTO.getPageIndex(), queryDTO.getPageSize());
        return saasOrderMapper.getSaasOrderListPage(page,queryDTO);
    }

    @Override
    public void exportList(SaasOrderListQueryDTO queryDTO, Integer timeZoneSecond, String lang, HttpServletResponse response) {
        List<SaasOrderListVO> voList = saasOrderMapper.getSaasOrderList(queryDTO);
        if (CollUtil.isEmpty(voList)) {
            return;
        }

        List<Integer> allTrans = new ArrayList<>();
        allTrans.addAll(SaasOrderConstant.OperateType.TRANS_CODE_LIST);
        allTrans.addAll(SaasPayConstant.CardPayType.TRANS_CODE_LIST);
        allTrans.addAll(SaasOrderConstant.OrderStatus.TRANS_CODE_LIST);
        Map<Integer, String> translate = languageTransService.translate(SaasOrderConstant.TRANS_TYPE.getType(), allTrans, lang);

        // 暂时默认CNY
        String currencySymbol = AccountConstant.CurrencyEnum.getSymbolByType(AccountConstant.CURRENCY_CNY);
        List<List<String>> result = new ArrayList<>();
        int i = 1;
        for (SaasOrderListVO vo : voList) {
            List<String> items = new ArrayList<>();
            items.add(String.valueOf(i));
            items.add(vo.getBusTradeNo());
            items.add(vo.getPayParentName());

            String operateTypeTrans = translate.get(SaasOrderConstant.OperateType.TYPE_TRANS_MAP.get(vo.getOperateType()));
            items.add(StringUtil.isNotBlank(operateTypeTrans) ?  operateTypeTrans : SaasOrderConstant.OperateType.getDescByType(vo.getOperateType()));
            items.add(currencySymbol + vo.getOrderAmount());

            setCardPayType(vo);
            String cardPayTypeTrans = translate.get(SaasPayConstant.CardPayType.TYPE_TRANS_MAP.get(vo.getCardPayType()));
            items.add(StringUtil.isNotBlank(cardPayTypeTrans) ? cardPayTypeTrans : SaasPayConstant.CardPayType.getDescByType(vo.getCardPayType()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.dateTimeToString(vo.getCreateTime()), timeZoneSecond));

            String orderStatusTrans = translate.get(SaasOrderConstant.OrderStatus.TYPE_TRANS_MAP.get(vo.getOrderStatus()));
            items.add(StringUtil.isNotBlank(orderStatusTrans) ?  orderStatusTrans : SaasOrderConstant.OrderStatus.getDescByOrderStatus(vo.getOrderStatus()));
            items.add(vo.getTradeNo());
            result.add(items);
            i++;
        }
        String tableHeaders = excelHeaderBuilderService.getSaasOrderListHeaders(lang);
        ExportExcelUtils.exportExcelByList(response, tableHeaders, "order_list_" + DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    private static void setCardPayType(SaasOrderListVO vo) {
        if (Objects.equals(vo.getOperateType(), SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType()) || Objects.equals(vo.getOperateType(), SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType())) {
            if (Objects.equals(vo.getLifetime(), CarConstant.ONE_YEAR)) {
                vo.setCardPayType(SaasPayConstant.CardPayType.ONE_YEAR_POINT.getCardPayType());
            } else if (Objects.equals(vo.getLifetime(), CarConstant.LIFE_LONG)) {
                vo.setCardPayType(SaasPayConstant.CardPayType.LIFETIME_POINT.getCardPayType());
            }
        } else if (Objects.equals(vo.getOperateType(), SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType()) || Objects.equals(vo.getOperateType(), SaasOrderConstant.OperateType.VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.getOperateType()) || Objects.equals(vo.getOperateType(), SaasOrderConstant.OperateType.SIM_CARD_RENEW.getOperateType())) {
            if (Objects.equals(vo.getLifetime(), CarConstant.ONE_YEAR)) {
                vo.setCardPayType(SaasPayConstant.CardPayType.ANNUAL_CARD.getCardPayType());
            } else if (Objects.equals(vo.getLifetime(), CarConstant.LIFE_LONG)) {
                vo.setCardPayType(SaasPayConstant.CardPayType.LIFETIME_CARD.getCardPayType());
            }
        }
    }

    @Override
    public SaasOrderDetailVO getOrderDetail(Long orderId,String busTradeNo) {
        SaasOrderDetailVO detailVO = saasOrderMapper.getOrderDetail(orderId,busTradeNo);
        if (Objects.nonNull(detailVO)) {
            Long carBatchId = detailVO.getCarBatchId();
            if (Objects.nonNull(carBatchId)) {
                // 获取订单设备批次
                LambdaQueryWrapper<SaasOrderCarBatch> orderCarBatchQuery = Wrappers.lambdaQuery(SaasOrderCarBatch.class)
                        .eq(SaasOrderCarBatch::getCarBatchId, carBatchId);
                List<SaasOrderCarBatch> carBatchList = saasOrderCarBatchService.list(orderCarBatchQuery);
                detailVO.setCarBatchVOList(BeanUtil.copyToList(carBatchList, SaasOrderDetailCarBatchVO.class));
            }
        }
        return detailVO;
    }

    @Override
    public List<String> getRenewalImeiList(String startTime, String endTime) {
        return saasOrderMapper.getRenewalImeiList(startTime, endTime);
    }

    @Override
    public RemoteSaasOrderResDto getOrder(Long batchId, List<Integer> operateTypeList) {
        return saasOrderMapper.getOrder(batchId, operateTypeList);
    }

    /**
     * 根据订单id列表批量查询订单信息
     *
     * @param orderIdList 订单id列表
     * @return 订单信息
     */
    @Override
    public List<RemoteSaasOrderResDto> getOrderListByOrderIds(List<Long> orderIdList) {
        if (CollUtil.isEmpty(orderIdList)){
            return Collections.emptyList();
        }
        return saasOrderMapper.getOrderListByOrderIds(orderIdList);
    }

    @Override
    public RemoteSaasOrderResDto getOrderByBusTradeNo(String busTradeNo) {
        return saasOrderMapper.getOrderByBusTradeNo(busTradeNo);
    }

    @Override
    public Long getCarBatchDeviceCount(Long carBatchId) {
        LambdaQueryWrapper<SaasOrderCarBatch> wrapper = Wrappers.lambdaQuery(SaasOrderCarBatch.class)
                .eq(SaasOrderCarBatch::getCarBatchId, carBatchId);
        return saasOrderCarBatchService.count(wrapper);
    }

    @Override
    public void cancelOrder(Long orderId, String busTradeNo) {
        SaasOrderDetailVO orderDetail = saasOrderMapper.getOrderDetail(orderId, busTradeNo);
        if (Objects.isNull(orderDetail)){
            throw new BaseException(ErrorTranslateCode.ORDER_NOT_EXIT);
        }
        if (!SaasOrderConstant.OrderStatus.WAITING.getOrderStatus().equals(orderDetail.getOrderStatus())){
            throw new BaseException(ErrorTranslateCode.ORDER_STATUS_ERROR);
        }
        SassOrderCancalService orderhandler = saasOrderCancalFactory.getOrderhandler(orderDetail.getOperateType());
        SaasOrder saasOrder = cn.hutool.core.bean.BeanUtil.copyProperties(orderDetail, SaasOrder.class);
        saasOrder.setStatus(orderDetail.getOrderStatus());
        orderhandler.cancelOrder(saasOrder);
    }
    
    @Override
    public BasePayOrderVO getUnPaidOrderDetail(String busTradeNo) {
        String redisJson = redisService.get(RedisConstant.SAAS_ORDER_DETAIL_KEY + busTradeNo);
        if (StringUtil.isBlank(redisJson)) {
            throw new BaseException(ErrorTranslateCode.ORDER_STATUS_ERROR);
        }
        return JSON.parseObject(redisJson, BasePayOrderVO.class);
    }

    @Override
    public List<RemoteSaasOrderDetailResDto> getListByBusTradeNoList(List<String> busTradeNoList) {
        if (CollectionUtils.isEmpty(busTradeNoList)) {
            return Collections.emptyList();
        }
        List<SaasOrder> saasOrderList = saasOrderMapper.getListByBusTradeNoList(busTradeNoList);
        List<Long> carBatchIdList = saasOrderList.stream()
                .map(SaasOrder::getCarBatchId)
                .collect(Collectors.toList());
        List<SaasOrderCarBatch> saasOrderCarBatchList = saasOrderCarBatchService.getList(carBatchIdList);
        Map<Long, List<SaasOrderCarBatch>> collect = saasOrderCarBatchList.stream()
                .collect(Collectors.groupingBy(SaasOrderCarBatch::getCarBatchId));
        List<RemoteSaasOrderDetailResDto> resList = new ArrayList<>(saasOrderList.size());
        for (SaasOrder saasOrder : saasOrderList) {
            RemoteSaasOrderDetailResDto remoteSaasOrderDetailResDto = new RemoteSaasOrderDetailResDto();
            remoteSaasOrderDetailResDto.setOrderId(saasOrder.getOrderId());
            remoteSaasOrderDetailResDto.setBusTradeNo(saasOrder.getBusTradeNo());
            remoteSaasOrderDetailResDto.setCarBatchId(saasOrder.getCarBatchId());
            remoteSaasOrderDetailResDto.setCarBatchList(SaasOrderCarBatchConverter.INSTANCE.toRemoteSaasOrderDetailCarBatchResDtoList(collect.get(saasOrder.getCarBatchId())));
            resList.add(remoteSaasOrderDetailResDto);
        }
        return resList;
    }

    @Override
    public List<RemoteRenewalCountForSaleArchive> getRenewalSaleArchiveList(String beginOfMonth, String endOfDate) {
        return saasOrderMapper.getRenewalSaleArchiveList(beginOfMonth, endOfDate);
    }

    @Override
    public RemoteSummaryOrderDeviceVo summaryOrderRenewedDeviceCount (RemoteSummaryOrderDeviceReqDto reqDto) {

        RemoteSummaryOrderDeviceVo summaryOrderDeviceVo = new RemoteSummaryOrderDeviceVo();
        if (CollectionUtils.isEmpty(reqDto.getEntIds())) {
            List<String> imeiList = saasOrderMapper.summaryOrderDeviceByRange(reqDto.getCurrentMonthBeginTime(), reqDto.getCurrentMonthEndTime());
            Set<String>  renewedCarSet = new HashSet<>(imeiList);

            int total = 0;
            if (CollectionUtils.isEmpty(reqDto.getWaitRenewalDeviceImeiList())) {
                total = renewedCarSet.size();
            } else {
                Set<String> waitRenewalCarSet = new HashSet<>(reqDto.getWaitRenewalDeviceImeiList());
                total = intersectionCalculation(waitRenewalCarSet, renewedCarSet);
                clearCollection(imeiList, waitRenewalCarSet, renewedCarSet);
            }
            summaryOrderDeviceVo.setTotalDevice(total);
        } else {

            List<SummaryOrderDeviceVo> summaryOrderDeviceVos = saasOrderMapper.summaryOrderDeviceByRangeWithGroupByEntIds(reqDto.getEntIds(), reqDto.getCurrentMonthBeginTime(), reqDto.getCurrentMonthEndTime());
            Map<Long, List<String>> totalMap = summaryOrderDeviceVos.stream()
                    .collect(Collectors.groupingBy(SummaryOrderDeviceVo::getEntId, Collectors.mapping(
                            // 映射规则：提取Vo中的imei
                            SummaryOrderDeviceVo::getImei, Collectors.toList())));


            //需要查询的每个客户对应的待续费设备id列表
            Map<Long, Set<String>> waitRenewalMap = reqDto
                    .getWaitRenewalDeviceReqDtoList()
                    .stream()
                    .collect(Collectors.groupingBy(RemoteWaitRenewalDeviceReqDto::getEntId, Collectors.mapping(RemoteWaitRenewalDeviceReqDto::getImei, Collectors.toSet())));

            //客户已经续费的设备列表与待续费设备id列表取交集，再计算出每个客户待续费设备中实际续费的设备数量
            Map<Long, Integer> groupByEntId = new HashMap<>();
            for (Map.Entry<Long, List<String>> longListEntry : totalMap.entrySet()) {
                Long entId = longListEntry.getKey();
                Set<String> renewedCarSet  = new HashSet<>(longListEntry.getValue());

                int total = 0;
                if (waitRenewalMap.isEmpty()) {
                    total = renewedCarSet.size();
                } else {
                    //已经续费设备id列表
                    total = intersectionCalculation(waitRenewalMap.getOrDefault(entId, Collections.emptySet()), renewedCarSet);
                }

                groupByEntId.put(entId, total);
            }

            summaryOrderDeviceVo.setGroupByEntId(groupByEntId);

            clearCollection(summaryOrderDeviceVos);
            totalMap.clear();
            waitRenewalMap.clear();
        }


        return summaryOrderDeviceVo;
    }

    private void clearCollection (Collection<?>... collections) {

        for (Collection<?> collection : collections) {
            collection.clear();
        }
    }

    public static int intersectionCalculation (Set<String> source, Set<String> target) {

        //用户待续费集合为空时，则直接返回用户已续费设备数量
        if (CollectionUtil.isEmpty(source)) {
            return target.size();
        }
        if (CollectionUtil.isEmpty(target)) {
            return 0;
        }
        Set<String> sourceSet = new HashSet<>(source);
        sourceSet.retainAll(target);
        return sourceSet.size();
    }
}
