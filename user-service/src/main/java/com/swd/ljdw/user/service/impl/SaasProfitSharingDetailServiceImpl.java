package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.feign.function.pack.RemoteSaasOrderService;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;
import com.swd.ljdw.commons.constant.AccountConstant;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.dto.SaasProfitSharingDetailQueryDTO;
import com.swd.ljdw.user.entity.dto.mid.profit.SaasEnterpriseProfitDTO;
import com.swd.ljdw.user.entity.po.SaasProfitSharingDetail;
import com.swd.ljdw.user.entity.vo.SaasAccountInfoVO;
import com.swd.ljdw.user.entity.vo.SaasProfitCalcAmountAndOrderIdVO;
import com.swd.ljdw.user.entity.vo.SaasProfitCalcAmountVO;
import com.swd.ljdw.user.entity.vo.SaasProfitSharingDetailListVO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.SaasProfitSharingDetailMapper;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.user.util.RedissonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Service
public class SaasProfitSharingDetailServiceImpl extends ServiceImpl<SaasProfitSharingDetailMapper, SaasProfitSharingDetail> implements SaasProfitSharingDetailService {

    @Autowired
    private SaasProfitSharingDetailMapper saasProfitSharingDetailMapper;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private RemoteSaasOrderService remoteSaasOrderService;
    @Autowired
    private FuncPackService funcPackService;
    @Autowired
    private RedissonUtils redissonUtils;
    @Autowired
    private SaasAccountInfoService saasAccountInfoService;
    @Autowired
    private SaasAccountInoutDetailService saasAccountInoutDetailService;

    /**
     * 分账详单列表查询
     * 2024-7-4：这里涉及到跨库查询（t_user库的t_saas_profit_sharing_detail表，t_function_package库的t_saas_order表）,通过应用层模拟join查询
     * @param queryDTO 查询dto
     * @return 分账详单列表的分页数据
     */
    @Override
    public IPage<SaasProfitSharingDetailListVO> getList(SaasProfitSharingDetailQueryDTO queryDTO) {
        // 参数校验
        if (queryDTO.getPageIndex() <= 0) {
            //todo [hjd]待完善异常处理
            throw new IllegalArgumentException("页码或页大小参数不合法");
        }
        queryDTO.setCurrency(StrUtil.isBlank(queryDTO.getCurrency()) ? AccountConstant.CURRENCY_CNY : queryDTO.getCurrency());


        IPage<SaasProfitSharingDetailListVO> page = new Page<>(queryDTO.getPageIndex(), queryDTO.getPageSize());
        Map<Long,RemoteSaasOrderResDto> orderInfoMap = new HashMap<>();
        List<Long> orderIdList = new ArrayList<>();

        if (StringUtils.isNotBlank(queryDTO.getBusTradeNo())) {
            // 有业务订单号条件优先查询订单
            RemoteSaasOrderResDto resDto = funcPackService.getOrderByBusTradeNo(queryDTO.getBusTradeNo());
            if (Objects.isNull(resDto)) {
                return page;
            }
            orderInfoMap.put(resDto.getOrderId(), resDto);
            orderIdList.add(resDto.getOrderId());
        }

        // 先分页查询分账详单，获取分账详单的信息
        Page<SaasProfitSharingDetailListVO> profitSharingDetailListPage;
        try {
            profitSharingDetailListPage = saasProfitSharingDetailMapper.getProfitSharingDetailList(page, queryDTO, orderIdList);
        } catch (Exception e) {
            //todo [hjd]待完善异常处理
            throw new RuntimeException("获取分账详单信息失败", e);
        }
        List<SaasProfitSharingDetailListVO> profitSharingDetailListVOList = profitSharingDetailListPage.getRecords();

        if (CollUtil.isNotEmpty(profitSharingDetailListVOList)) {
            if (StringUtils.isBlank(queryDTO.getBusTradeNo())) {
                // 没有业务订单号条件 根据订单id查询订单
                orderIdList.addAll(profitSharingDetailListVOList.stream()
                        .map(SaasProfitSharingDetailListVO::getOrderId)
                        .collect(Collectors.toList()));
                orderInfoMap.putAll(getOrderListByOrderIds(orderIdList));
            }

            for (SaasProfitSharingDetailListVO vo : profitSharingDetailListVOList){
                RemoteSaasOrderResDto orderInfo = orderInfoMap.get(vo.getOrderId());
                if (Objects.nonNull(orderInfo)) {
                    vo.setOrderId(orderInfo.getOrderId());
                    vo.setOrderAmount(orderInfo.getAmount());
                    vo.setBusTradeNo(orderInfo.getBusTradeNo());
                    vo.setPayUserBelongEntName(orderInfo.getPayParentName());
                }
            }
        }

        return profitSharingDetailListPage;
    }

    @Override
    public void exportList(SaasProfitSharingDetailQueryDTO queryDTO, Integer timeZoneSecond, String lang, HttpServletResponse response) {
        queryDTO.setPageSize(-1);
        IPage<SaasProfitSharingDetailListVO> pageResult = this.getList(queryDTO);
        List<SaasProfitSharingDetailListVO> voList = pageResult.getRecords();

        List<List<String>> result = new ArrayList<>();
        int i = 1;
        for (SaasProfitSharingDetailListVO vo : voList) {
            String currencySymbol = AccountConstant.CurrencyEnum.getSymbolByType(vo.getCurrency());
            List<String> items = new ArrayList<>();
            items.add(String.valueOf(i));
            items.add(vo.getProfitNo());
            items.add(currencySymbol + vo.getProfitAmount());
            items.add(ProfitSharingConstant.ProfitStatus.getDescByStatus(vo.getStatus()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(vo.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), timeZoneSecond));
            items.add(vo.getBusTradeNo());
            items.add(vo.getPayUserBelongEntName());
            items.add(currencySymbol + vo.getOrderAmount());
            result.add(items);
            i++;
        }
        String tableHeaders = excelHeaderBuilderService.getSaasProfitSharingDetailHeaders(lang);
        ExportExcelUtils.exportExcelByList(response, tableHeaders, "profit_sharing_detail_" + DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    /**
     * 分账详单：获取分账金额
     * 2024-7-4：这里涉及到跨库查询（t_user库的t_saas_profit_sharing_detail表，t_function_package库的t_saas_order表）,通过应用层模拟join查询
     * @param queryDTO 查询dto
     * @return 分账总金额
     */
    @Override
    public SaasProfitCalcAmountVO getCalcAmount(SaasProfitSharingDetailQueryDTO queryDTO) {
        String currency = StrUtil.isBlank(queryDTO.getCurrency()) ? AccountConstant.CURRENCY_CNY : queryDTO.getCurrency();
        queryDTO.setCurrency(currency);
//        if (StrUtil.isBlank(queryDTO.getStartTime()) || StrUtil.isBlank(queryDTO.getEndTime())) {
//            //todo [hjd]待完善异常处理
//            throw new IllegalArgumentException("开始时间或结束时间参数不合法");
//        }

        Map<Long, RemoteSaasOrderResDto> orderInfoMap = new HashMap<>();
        List<Long> orderIdList = new ArrayList<>();
        if (StringUtils.isNotBlank(queryDTO.getBusTradeNo())) {
            // 有业务订单号条件优先查询订单
            RemoteSaasOrderResDto resDto = funcPackService.getOrderByBusTradeNo(queryDTO.getBusTradeNo());
            if (Objects.isNull(resDto)) {
                return new SaasProfitCalcAmountVO(BigDecimal.ZERO,AccountConstant.CurrencyEnum.getSymbolByType(currency) + BigDecimal.ZERO);
            }
            orderInfoMap.put(resDto.getOrderId(), resDto);
            orderIdList.add(resDto.getOrderId());
        }

        // 获取分账详单列表的金额与对应的订单id
        List<SaasProfitCalcAmountAndOrderIdVO> calcAmountTmpList = saasProfitSharingDetailMapper.getCalcAmountTmp(queryDTO, orderIdList);

        if (calcAmountTmpList.isEmpty()) {
            return new SaasProfitCalcAmountVO(BigDecimal.ZERO,AccountConstant.CurrencyEnum.getSymbolByType(currency) + BigDecimal.ZERO);
        }

        if (StringUtils.isBlank(queryDTO.getBusTradeNo())) {
            // 没有业务订单号条件 根据订单id查询订单
            orderIdList.addAll(calcAmountTmpList.stream()
                    .map(SaasProfitCalcAmountAndOrderIdVO::getOrderId)
                    .collect(Collectors.toList()));
            orderInfoMap.putAll(getOrderListByOrderIds(orderIdList));
        }

        //3. 计算分账总金额
        BigDecimal calcAmount = BigDecimal.ZERO;
        for (SaasProfitCalcAmountAndOrderIdVO vo : calcAmountTmpList){
            if (orderInfoMap.containsKey(vo.getOrderId())){
                calcAmount = calcAmount.add(vo.getCalcAmount());
            }
        }

        return new SaasProfitCalcAmountVO(calcAmount, AccountConstant.CurrencyEnum.getSymbolByType(currency) + calcAmount);
    }


    /**
     * 查询订单
     *
     * @param orderIdList 订单id列表
     * @return 订单map
     */
    private Map<Long,RemoteSaasOrderResDto> getOrderListByOrderIds(List<Long> orderIdList) {
        Map<Long,RemoteSaasOrderResDto> orderMap = new HashMap<>(orderIdList.size());
        try {
            List<RemoteSaasOrderResDto> orderResDtoList = remoteSaasOrderService.getOrderListByOrderIds(orderIdList).getData();
            orderResDtoList.forEach(orderResDto -> orderMap.putIfAbsent(orderResDto.getOrderId(), orderResDto));
        } catch (Exception e) {
            //todo [hjd]待完善异常处理
            throw new RuntimeException("获取订单信息失败", e);
        }
        return orderMap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<SaasProfitSharingDetail> generateAndSaveBatch(List<SaasEnterpriseProfitDTO> enterpriseProfitDTOList, Long orderId, BigDecimal totalAmount) {
        // 入参校验
        if (CollUtil.isEmpty(enterpriseProfitDTOList)) {
            log.error("入参有误！生成分账详单失败！");
            throw new BaseException(SourceErrorType.SERVICE);
        }
        // 产生分账详单
        List<SaasProfitSharingDetail> profitSharingDetailList = new ArrayList<>(enterpriseProfitDTOList.size());
        for (SaasEnterpriseProfitDTO profitDTO : enterpriseProfitDTOList) {
            SaasProfitSharingDetail profitSharingDetail = new SaasProfitSharingDetail(
                    generateProfitNo(),
                    orderId,
                    profitDTO.getEntId(),
                    profitDTO.getEntName(),
                    totalAmount,
                    profitDTO.getProfit(),
                    profitDTO.getCurrency(),
                    ProfitSharingConstant.PROFIT_SHARING_DETAIL_STATUS_FREEZE
            );
            profitSharingDetailList.add(profitSharingDetail);
        }
        this.saveBatch(profitSharingDetailList);
        return profitSharingDetailList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void profitFreeze(SaasProfitSharingDetail profitSharingDetail) {
        Long id = profitSharingDetail.getId();
        String lockName = RedisConstant.SAAS_ORDER_PROFIT_UNFREEZE_LOCK + id;
        try {
            Boolean lock = redissonUtils.tryLockWithDog(lockName);
            if (!lock) {
                log.info("saas-订单分账解冻获取锁失败");
                return;
            }
            log.info("saas-订单分账{}获取锁成功", id);
            // 扣除冻结账户和增加可用金额，增加累计金额
            Long entId = profitSharingDetail.getEntId();
            String currency = profitSharingDetail.getCurrency();
            BigDecimal amount = profitSharingDetail.getAmount();
            log.info("saas-分账订单{}开始解冻", id);
            // 获取冻结账号
            SaasAccountInfoVO frozenAccount = saasAccountInfoService.getProfitAccount(entId, currency, AccountConstant.ACCOUNT_TYPE_FROZEN);
            // 扣除冻结余额
            int alter = saasAccountInfoService.subBalance(frozenAccount.getId(), amount);
            if (alter <= 0) {
                log.error("企业{}解冻分账订单{},扣除冻结金额时失败！", entId, id);
                throw new BaseException(SourceErrorType.SERVICE);
            }
            // 生成冻结账户支出明细
            saasAccountInoutDetailService.generateAndSaveOne(frozenAccount.getId(),
                    profitSharingDetail.getProfitNo(),
                    AccountConstant.InoutTypeEnum.OUT.getInoutType(),
                    AccountConstant.TradeTypeEnum.PROFIT_SHARING_UNFROZEN.getTradeType(),
                    amount);
            // 获取可用账户
            SaasAccountInfoVO availableAccount = saasAccountInfoService.getProfitAccount(entId, currency, AccountConstant.ACCOUNT_TYPE_AVAILABLE);
            // 增加可用余额
            int add = saasAccountInfoService.addBalance(availableAccount.getId(), amount);
            if (add <= 0) {
                log.error("企业{}解冻分账订单{},增加可用金额时失败！", entId, id);
                throw new BaseException(SourceErrorType.SERVICE);
            }
            // 生成可用账户收入明细
            saasAccountInoutDetailService.generateAndSaveOne(availableAccount.getId(),
                    profitSharingDetail.getProfitNo(),
                    AccountConstant.InoutTypeEnum.IN.getInoutType(),
                    AccountConstant.TradeTypeEnum.PROFIT_SHARING.getTradeType(),
                    amount);
            LambdaUpdateWrapper<SaasProfitSharingDetail> profitSharingDetailUpdate = Wrappers.lambdaUpdate(SaasProfitSharingDetail.class)
                    .set(SaasProfitSharingDetail::getStatus, ProfitSharingConstant.PROFIT_SHARING_DETAIL_STATUS_SUCCESS)
                    .eq(SaasProfitSharingDetail::getId, id);
            this.update(profitSharingDetailUpdate);
            log.info("saas-分账订单{}更新状态成功", id);
        } catch (Exception e) {
            log.error("saas-订单分账解冻失败,分账订单={}", id, e);
            if (Objects.equals(profitSharingDetail.getStatus(), ProfitSharingConstant.PROFIT_SHARING_DETAIL_STATUS_FREEZE)) {
                LambdaUpdateWrapper<SaasProfitSharingDetail> profitSharingDetailUpdate = Wrappers.lambdaUpdate(SaasProfitSharingDetail.class)
                        .set(SaasProfitSharingDetail::getStatus, ProfitSharingConstant.PROFIT_SHARING_DETAIL_STATUS_FAIL)
                        .eq(SaasProfitSharingDetail::getId, id);
                this.update(profitSharingDetailUpdate);
            }
        } finally {
            redissonUtils.unlock(lockName);
            log.info("saas-订单分账{}释放锁成功", id);
        }
    }

    /**
     * 生成分账编号：REA+年月日时分秒+4位随机数
     */
    private String generateProfitNo() {
        String nowTime = DateTimeUtil.getNowTimeFormat(DatePattern.PURE_DATETIME_PATTERN);
        int random = (int) ((Math.random() * 9 + 1) * 1000);
        return "REA" + nowTime + random;
    }

}
