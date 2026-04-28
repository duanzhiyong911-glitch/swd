package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.constant.AccountConstant;
import com.swd.ljdw.user.convertor.AccountInoutDetailConvertor;
import com.swd.ljdw.user.entity.dto.SaasAccountInoutDetailQueryDTO;
import com.swd.ljdw.user.entity.dto.mid.profit.SaasEnterpriseProfitDTO;
import com.swd.ljdw.user.entity.po.SaasProfitSharingDetail;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfo;
import com.swd.ljdw.user.entity.pojo.profit.AccountInoutDetail;
import com.swd.ljdw.user.entity.vo.SaasAccountInoutDetailBalanceVO;
import com.swd.ljdw.user.entity.vo.SaasAccountInoutDetailVO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.AccountInoutDetailMapper;
import com.swd.ljdw.user.service.ExcelHeaderBuilderService;
import com.swd.ljdw.user.service.SaasAccountInfoService;
import com.swd.ljdw.user.service.SaasAccountInoutDetailService;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Service
public class SaasAccountInoutDetailServiceImpl extends ServiceImpl<AccountInoutDetailMapper, AccountInoutDetail> implements SaasAccountInoutDetailService {

    @Autowired
    private AccountInoutDetailMapper accountInoutDetailMapper;
    @Autowired
    private SaasAccountInfoService saasAccountInfoService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;

    @Override
    public SaasAccountInoutDetailVO getById(Long id) {
        AccountInoutDetail accountInoutDetail = accountInoutDetailMapper.selectById(id);
        return AccountInoutDetailConvertor.INSTANCE.poToVo(accountInoutDetail);
    }

    @Override
    public Page<SaasAccountInoutDetailVO> getList(SaasAccountInoutDetailQueryDTO queryDTO) {
        String currency = StrUtil.isBlank(queryDTO.getCurrency()) ? AccountConstant.CURRENCY_CNY : queryDTO.getCurrency();
        Integer accountType = Objects.isNull(queryDTO.getAccountType()) ? AccountConstant.ACCOUNT_TYPE_AVAILABLE : queryDTO.getAccountType();
        LambdaQueryWrapper<AccountInfo> accountQueryWrapper = new LambdaQueryWrapper<>();
        accountQueryWrapper.eq(AccountInfo::getEntId, queryDTO.getEntId());
        accountQueryWrapper.eq(AccountInfo::getCurrency, currency);
        accountQueryWrapper.eq(AccountInfo::getAccountType, accountType);
        AccountInfo accountInfo = saasAccountInfoService.getOne(accountQueryWrapper);
        if (Objects.isNull(accountInfo)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        LambdaQueryWrapper<AccountInoutDetail> queryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getBusTradeNo())) {
            queryWrapper.eq(AccountInoutDetail::getBusTradeNo, queryDTO.getBusTradeNo());
        }
        if (Objects.nonNull(queryDTO.getInoutType())) {
            queryWrapper.eq(AccountInoutDetail::getInOutType, queryDTO.getInoutType());
        }
        if (Objects.nonNull(queryDTO.getTradeType())) {
            queryWrapper.eq(AccountInoutDetail::getTradeType, queryDTO.getTradeType());
        }
        queryWrapper.eq(AccountInoutDetail::getAccountId, accountInfo.getId());
        // 查询只需要查可用余额交易类型
        queryWrapper.in(AccountInoutDetail::getTradeType, AccountConstant.TradeTypeEnum.QUERY_INOUT_TYPE_LIST);
        queryWrapper.eq(AccountInoutDetail::getCurrency, currency);
        queryWrapper.last("order by create_time desc");
        if (StrUtil.isNotBlank(queryDTO.getStartTime()) && StrUtil.isNotBlank(queryDTO.getEndTime())) {
            queryWrapper.between(AccountInoutDetail::getCreateTime, queryDTO.getStartTime(), queryDTO.getEndTime());
        }
        Page<AccountInoutDetail> page = new Page<>(queryDTO.getPageIndex(), queryDTO.getPageSize());
        Page<AccountInoutDetail> selectPage = accountInoutDetailMapper.selectPage(page, queryWrapper);
        List<AccountInoutDetail> poList = selectPage.getRecords();
        List<SaasAccountInoutDetailVO> voList = AccountInoutDetailConvertor.INSTANCE.poListToVoList(poList);
        // 补充交易类型和收支类型和符号文本
        this.fillTradeTypeAndInoutType(voList, currency);
        Page<SaasAccountInoutDetailVO> pageResult = new Page<>(queryDTO.getPageIndex(), queryDTO.getPageSize(), selectPage.getTotal());
        pageResult.setRecords(voList);
        return pageResult;
    }

    /**
     * 补充交易类型和收支类型和符号文本
     */
    private void fillTradeTypeAndInoutType(List<SaasAccountInoutDetailVO> voList, String currency) {
        for (SaasAccountInoutDetailVO vo : voList) {
            Integer inOutType = vo.getInOutType();
            vo.setInoutTypeStr(AccountConstant.InoutTypeEnum.getDescByType(inOutType));
            vo.setAmountStr(AccountConstant.InoutTypeEnum.getSymbolByType(inOutType)
                    + AccountConstant.CurrencyEnum.getSymbolByType(currency)
                    + vo.getAmount());
            vo.setTradeTypeStr(AccountConstant.TradeTypeEnum.getDescByType(vo.getTradeType()));
            vo.setBalanceStr(AccountConstant.CurrencyEnum.getSymbolByType(currency) + vo.getBalance());
        }
    }

    @Override
    public void exportList(SaasAccountInoutDetailQueryDTO queryDTO, Integer timeZoneSecond, String lang, HttpServletResponse response) {
        queryDTO.setPageSize(-1);
        Page<SaasAccountInoutDetailVO> pageResult = this.getList(queryDTO);
        List<SaasAccountInoutDetailVO> voList = pageResult.getRecords();
        List<List<String>> result = new ArrayList<>();
        int i = 1;
        for (SaasAccountInoutDetailVO vo : voList) {
            List<String> items = new ArrayList<>();
            items.add(String.valueOf(i));
            items.add(vo.getAmountStr());
            items.add(vo.getBalanceStr());
            items.add(vo.getTradeTypeStr());
            items.add(vo.getBusTradeNo());
            items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.dateTimeToString(vo.getCreateTime()), timeZoneSecond));
            result.add(items);
            i++;
        }
        String tableHeaders = excelHeaderBuilderService.getSaasAccountInoutDetailHeaders(lang);
        ExportExcelUtils.exportExcelByList(response, tableHeaders, "account_inout_detail_" + DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @Override
    public SaasAccountInoutDetailBalanceVO getCalcBalance(SaasAccountInoutDetailQueryDTO queryDTO) {
        String currency = StrUtil.isBlank(queryDTO.getCurrency()) ? AccountConstant.CURRENCY_CNY : queryDTO.getCurrency();
        Integer accountType = Objects.isNull(queryDTO.getAccountType()) ? AccountConstant.ACCOUNT_TYPE_AVAILABLE : queryDTO.getAccountType();
        LambdaQueryWrapper<AccountInfo> accountQueryWrapper = new LambdaQueryWrapper<>();
        accountQueryWrapper.eq(AccountInfo::getEntId, queryDTO.getEntId());
        accountQueryWrapper.eq(AccountInfo::getCurrency, currency);
        accountQueryWrapper.eq(AccountInfo::getAccountType, accountType);
        AccountInfo accountInfo = saasAccountInfoService.getOne(accountQueryWrapper);
        if (Objects.isNull(accountInfo)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        LambdaQueryWrapper<AccountInoutDetail> queryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getBusTradeNo())) {
            queryWrapper.eq(AccountInoutDetail::getBusTradeNo, queryDTO.getBusTradeNo());
        }
        if (Objects.nonNull(queryDTO.getInoutType())) {
            queryWrapper.eq(AccountInoutDetail::getInOutType, queryDTO.getInoutType());
        }
        if (Objects.nonNull(queryDTO.getTradeType())) {
            queryWrapper.eq(AccountInoutDetail::getTradeType, queryDTO.getTradeType());
        }
        queryWrapper.eq(AccountInoutDetail::getAccountId, accountInfo.getId());
        // 查询只需要查可用余额交易类型
        queryWrapper.in(AccountInoutDetail::getTradeType, AccountConstant.TradeTypeEnum.QUERY_INOUT_TYPE_LIST);
        queryWrapper.eq(AccountInoutDetail::getCurrency, currency);

        List<AccountInoutDetail> detailList = accountInoutDetailMapper.selectList(queryWrapper);

        BigDecimal calcBalance = BigDecimal.ZERO;
        for (AccountInoutDetail detail : detailList) {
            if (Objects.equals(detail.getInOutType(), AccountConstant.InoutTypeEnum.IN.getInoutType())) {
                calcBalance = calcBalance.add(detail.getAmount());
            }
            if (Objects.equals(detail.getInOutType(), AccountConstant.InoutTypeEnum.OUT.getInoutType())) {
                calcBalance = calcBalance.subtract(detail.getAmount());
            }
        }
        return new SaasAccountInoutDetailBalanceVO(calcBalance, transferSymbol(calcBalance, currency));
    }

    private String transferSymbol(BigDecimal price, String currency) {
        String sign = price.compareTo(BigDecimal.ZERO) >= 0 ? AccountConstant.PLUS : AccountConstant.MINUS;
        return sign + AccountConstant.CurrencyEnum.getSymbolByType(currency) + price;
    }

    @Override
    public void generateAndSaveOne(Long accountId, String busTradeNo, Integer inoutType, Integer tradeType, BigDecimal flowAmount) {
        AccountInoutDetail inoutDetail = this.generateOne(accountId, busTradeNo, inoutType, tradeType, flowAmount);
        this.save(inoutDetail);
    }

    @Override
    public AccountInoutDetail generateOne(Long accountId, String busTradeNo, Integer inoutType, Integer tradeType, BigDecimal flowAmount) {
        // 入参校验
        if (Objects.isNull(inoutType) || Objects.isNull(tradeType) || Objects.isNull(flowAmount) || flowAmount.compareTo(BigDecimal.ZERO) < 0) {
            log.error("入参有误！生成账户收支明细失败！");
            throw new BaseException(SourceErrorType.SERVICE);
        }
        // 通过账户id查询账户信息
        LambdaQueryWrapper<AccountInfo> accountQuery = Wrappers.lambdaQuery(AccountInfo.class)
                .eq(AccountInfo::getId, accountId);
        AccountInfo accountInfo = saasAccountInfoService.getOne(accountQuery);
        if (Objects.isNull(accountInfo)) {
            log.error("服务商账户{}不存在！生成账户收支明细失败！", accountId);
            throw new BaseException(SourceErrorType.SERVICE);
        }
        AccountInoutDetail inoutDetail = new AccountInoutDetail();
        inoutDetail.setAccountId(accountId);
        inoutDetail.setAccountName(accountInfo.getName());
        inoutDetail.setBusTradeNo(busTradeNo);
        inoutDetail.setInOutType(inoutType);
        inoutDetail.setTradeType(tradeType);
        inoutDetail.setAmount(flowAmount);
        inoutDetail.setBalance(accountInfo.getBalance());
        inoutDetail.setCurrency(accountInfo.getCurrency());
        return inoutDetail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateAndSaveBatch(List<SaasEnterpriseProfitDTO> enterpriseProfitDTOList, List<SaasProfitSharingDetail> profitSharingDetailList, Integer inoutType, Integer tradeType) {
        // 入参校验
        if (CollUtil.isEmpty(enterpriseProfitDTOList) || Objects.isNull(inoutType) || Objects.isNull(tradeType)) {
            log.error("入参有误！生成账户收支明细失败！");
            throw new BaseException(SourceErrorType.SERVICE);
        }
        // 生成账户收支明细
        List<AccountInoutDetail> inoutDetails = new ArrayList<>(enterpriseProfitDTOList.size());
        Map<Long, String> enterpriseProfitSharingDetailMap = profitSharingDetailList.stream()
                .collect(Collectors.toMap(SaasProfitSharingDetail::getEntId, SaasProfitSharingDetail::getProfitNo, (oldVal, newVal) -> oldVal));
        for (SaasEnterpriseProfitDTO profitDTO : enterpriseProfitDTOList) {
            Long accountId = profitDTO.getAccountId();
            BigDecimal profit = profitDTO.getProfit();
            // 获取分账单号
            String profitNo = enterpriseProfitSharingDetailMap.get(profitDTO.getEntId());
            AccountInoutDetail inoutDetail = this.generateOne(
                    accountId,
                    profitNo,
                    inoutType,
                    tradeType,
                    profit);
            inoutDetails.add(inoutDetail);
        }
        this.saveBatch(inoutDetails);
    }

}
