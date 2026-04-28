package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.constant.AccountConstant;
import com.swd.ljdw.user.convertor.AccountInfoConvertor;
import com.swd.ljdw.user.entity.dto.SaasAccountInfoQueryDTO;
import com.swd.ljdw.user.entity.dto.SaasAccountInfoSaveDTO;
import com.swd.ljdw.user.entity.dto.SaasAccountInfoUpdateDTO;
import com.swd.ljdw.user.entity.dto.mid.profit.SaasEnterpriseProfitDTO;
import com.swd.ljdw.user.entity.dto.res.enterprise.ResDto;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfo;
import com.swd.ljdw.user.entity.vo.SaasAccountBalanceVO;
import com.swd.ljdw.user.entity.vo.SaasAccountInfoListVO;
import com.swd.ljdw.user.entity.vo.SaasAccountInfoVO;
import com.swd.ljdw.user.enums.AccountTypeEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.AccountInfoMapper;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.ExcelHeaderBuilderService;
import com.swd.ljdw.user.service.SaasAccountInfoService;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.user.util.RedissonUtils;
import com.swd.ljdw.user.util.validator.ValidatorUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;

/**
 * @author zcone
 */
@Service
public class SaasAccountInfoServiceImpl extends ServiceImpl<AccountInfoMapper, AccountInfo> implements SaasAccountInfoService {

    @Autowired
    private AccountInfoMapper accountInfoMapper;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private RedissonUtils redissonUtils;

    @Override
    public void save(SaasAccountInfoSaveDTO saveDTO) {
        AccountInfo accountInfo = AccountInfoConvertor.INSTANCE.saveDtoToPo(saveDTO);
        accountInfoMapper.insert(accountInfo);
    }

    @Override
    public void saveBatch(List<SaasAccountInfoSaveDTO> saveDTOList) {
        List<AccountInfo> accountInfoList = AccountInfoConvertor.INSTANCE.saveDtoListToPoList(saveDTOList);
        this.saveBatch(accountInfoList);
    }

    @Override
    public void update(SaasAccountInfoUpdateDTO updateDTO) {
        AccountInfo accountInfo = accountInfoMapper.selectById(updateDTO.getId());
        if (Objects.isNull(accountInfo)) {
             throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        LambdaUpdateWrapper<AccountInfo> updateWrapper = new LambdaUpdateWrapper<>();
        if (StrUtil.isNotBlank(updateDTO.getAccountName())) {
            updateWrapper.eq(AccountInfo::getName, updateDTO.getAccountName());
        }
        if (Objects.nonNull(updateDTO.getStatus())) {
            updateWrapper.eq(AccountInfo::getStatus, updateDTO.getStatus());
        }
        accountInfoMapper.update(accountInfo,updateWrapper);
    }

    @Override
    public void deleteById(Long id) {
        accountInfoMapper.deleteById(id);
    }

    @Override
    public SaasAccountInfoVO getById(Long id) {
        AccountInfo saasAccountInfo = accountInfoMapper.selectById(id);
        return AccountInfoConvertor.INSTANCE.poToVo(saasAccountInfo);
    }

    @Override
    public Page<SaasAccountInfoListVO> getList(SaasAccountInfoQueryDTO queryDTO) {
        String currency = StrUtil.isBlank(queryDTO.getCurrency()) ? ProfitSharingConstant.CURRENCY_TYPE_CNY : queryDTO.getCurrency();
        List<Long> allChildEntId = enterpriseService.getAllChildId(queryDTO.getEntId());
        if (CollUtil.isEmpty(allChildEntId)) {
            return new Page<>();
        }

        Page<SaasAccountInfoListVO> page = new Page<>(queryDTO.getPageIndex(), queryDTO.getPageSize());

        return accountInfoMapper.getList(page, allChildEntId, queryDTO.getAccountName(), currency);
    }

    @Override
    public void exportList(SaasAccountInfoQueryDTO queryDTO, String lang, HttpServletResponse response) {
        queryDTO.setPageSize(-1);
        Page<SaasAccountInfoListVO> pageResult = this.getList(queryDTO);
        List<SaasAccountInfoListVO> voList = pageResult.getRecords();
        List<List<String>> result = new ArrayList<>();
        int i = 1;
        for (SaasAccountInfoListVO vo : voList) {
            List<String> items = new ArrayList<>();
            items.add(String.valueOf(i));
            items.add(vo.getName());
            String currencySymbol = AccountConstant.CurrencyEnum.getSymbolByType(vo.getCurrency());
            items.add(currencySymbol + vo.getTotalBalance());
            items.add(currencySymbol + vo.getAvailableBalance());
            items.add(currencySymbol + vo.getFreezeBalance());
            result.add(items);
            i++;
        }
        String tableHeaders = excelHeaderBuilderService.getSaasAccountInfoHeaders(lang);
        ExportExcelUtils.exportExcelByList(response, tableHeaders, "account_" + DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @Override
    public SaasAccountBalanceVO getAccountBalance(Long entId, String currency) {
        currency = StrUtil.isBlank(currency) ? ProfitSharingConstant.CURRENCY_TYPE_CNY : currency;
        ResDto entVo = enterpriseService.get(entId);
        if (Objects.isNull(entVo)) {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        SaasAccountBalanceVO accountBalance =accountInfoMapper.getSingleEntBalance(entVo.getEntId(), currency);
        if (Objects.isNull(accountBalance)){
            accountBalance = new SaasAccountBalanceVO(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }
        return accountBalance;
    }

    @Override
    public SaasAccountInfoVO getProfitAccount(Long entId, String currency, Integer accountType) {
        if (Objects.isNull(entId) || Objects.equals(ValidatorUtils.isValidCurrency(currency), Boolean.FALSE)) {
            return new SaasAccountInfoVO();
        }
        accountType = Optional.ofNullable(accountType).orElse(AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE.getAccountType());
        LambdaQueryWrapper<AccountInfo> accountQuery = Wrappers.lambdaQuery(AccountInfo.class)
                .eq(AccountInfo::getEntId, entId)
                .eq(AccountInfo::getCurrency, currency)
                .eq(AccountInfo::getAccountType, accountType)
                .eq(AccountInfo::getStatus, AccountConstant.ACCOUNT_STATUS_ENABLE);
        AccountInfo accountInfo = this.getOne(accountQuery);
        return AccountInfoConvertor.INSTANCE.poToVo(accountInfo);
    }

    @Override
    public List<SaasAccountInfoVO> getProfitAccountBatch(Set<Long> entIds, String currency, Integer accountType) {
        if (CollUtil.isEmpty(entIds) || Objects.equals(ValidatorUtils.isValidCurrency(currency), Boolean.FALSE)) {
            return Collections.emptyList();
        }
        accountType = Optional.ofNullable(accountType).orElse(AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE.getAccountType());
        LambdaQueryWrapper<AccountInfo> accountQuery = Wrappers.lambdaQuery(AccountInfo.class)
                .in(AccountInfo::getEntId, entIds)
                .eq(AccountInfo::getCurrency, currency)
                .eq(AccountInfo::getAccountType, accountType)
                .eq(AccountInfo::getStatus, AccountConstant.ACCOUNT_STATUS_ENABLE);
        List<AccountInfo> list = this.list(accountQuery);
        return AccountInfoConvertor.INSTANCE.poListToVoList(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addBalanceBatch(List<SaasEnterpriseProfitDTO> enterpriseProfitDTOList) {
        if (CollUtil.isEmpty(enterpriseProfitDTOList)) {
            return -1;
        }
        int alert = 0;
        for (SaasEnterpriseProfitDTO enterpriseProfitDTO : enterpriseProfitDTOList) {
            Long accountId = enterpriseProfitDTO.getAccountId();
            BigDecimal profit = enterpriseProfitDTO.getProfit();
            String lockName = RedisConstant.SAAS_ORDER_PROFIT_ACCOUNT_LOCK + enterpriseProfitDTO.getEntId();
            try {
                Boolean lock = redissonUtils.tryLockWithDog(lockName);
                if (!lock) {
                    continue;
                }
                int addBalance = accountInfoMapper.addBalance(accountId, profit, DateTimeUtil.getUTCDate());
                alert += addBalance;
            } finally {
                redissonUtils.unlock(lockName);
            }
        }
        return alert;
    }

    @Override
    public int addBalance(Long accountId, BigDecimal amount) {
        if (Objects.isNull(accountId) || Objects.isNull(amount) || amount.compareTo(BigDecimal.ZERO) < 0) {
            return -1;
        }
        return accountInfoMapper.addBalance(accountId, amount, DateTimeUtil.getUTCDate());
    }

    @Override
    public int subBalance(Long accountId, BigDecimal amount) {
        if (Objects.isNull(accountId) || Objects.isNull(amount) || amount.compareTo(BigDecimal.ZERO) < 0) {
            return -1;
        }
        return accountInfoMapper.subBalance(accountId, amount, DateTimeUtil.getUTCDate());
    }

}
