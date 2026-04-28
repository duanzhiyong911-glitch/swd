package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoney;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.enums.AccountInOutTypeEnum;
import com.swd.ljdw.user.enums.TradeTypeEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.AccountInoutDetailMapper;
import com.swd.ljdw.user.service.IAccountInfoService;
import com.swd.ljdw.user.service.IAccountInoutDetailService;
import com.swd.ljdw.user.util.SnowflakeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AccountInoutDetailServiceImpl extends ServiceImpl<AccountInoutDetailMapper, AccountInoutDetail> implements IAccountInoutDetailService {

    /**
     * mapper接口
     */
    @Autowired
    private AccountInoutDetailMapper accountInoutDetailMapper;

    @Autowired
    private IAccountInfoService accountInfoService;

    private final int idLen = 19;

    /**
     * 雪花算法
     *
     * @return the string
     */
    private Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }


    /**
     * 获取id的区间，查询用
     *
     * @param idStr id
     * @return 查询的区间
     */
    private Long[] getIdRange(String idStr) {
        //hutool 雪花算法id长度 1618539388772286464
        int length = idStr.length();
        int zeroLen = idLen - length;
        long id = Long.parseLong(idStr);
        long idIns = id + 1;
        StringBuilder begin = new StringBuilder(idStr);
        StringBuilder end = new StringBuilder(Long.toString(idIns));
        for (int i = 0; i < zeroLen; i++) {
            begin.append("0");
            end.append("0");
        }
        long beginId = Long.parseLong(begin.toString());
        long endId = Long.parseLong(end.toString());
        return new Long[]{beginId, endId};
    }

    @Override
    public PageVO<AccountInoutDetailDTO> selectPage(int pageNo, int pageSize,List<Long> accountIds, String busTradeNo,
                                                    Date beginTime, Date endTime, Integer inOutType, Integer tradeType) {
        PageVO<AccountInoutDetailDTO> pageVO = new PageVO<>();
        int offset = (pageNo - 1) * pageSize;
        List<AccountInoutDetailDTO> list = accountInoutDetailMapper.selectPageComplex(offset, pageSize, accountIds,busTradeNo, beginTime, endTime, inOutType, tradeType);
        Long total = accountInoutDetailMapper.selectPageCount(accountIds,busTradeNo, beginTime, endTime, inOutType, tradeType);

        pageVO.setData(list);
        pageVO.setTotal(total);
        return pageVO;
    }

    @Override
    public List<AccountInoutDetailDTO> selectList(List<Long> accountIds, String busTradeNo, Date beginTime, Date endTime, Integer inOutType, Integer tradeType) {
        return accountInoutDetailMapper.selectAccountInoutDetailList(accountIds,busTradeNo, beginTime, endTime, inOutType, tradeType);
    }

    @Override
    public AccountInoutDetailDTO selectById(Long id) {
        AccountInoutDetail accountInoutDetail = accountInoutDetailMapper.selectById(id);
        return BeanUtil.copyProperties(accountInoutDetail, AccountInoutDetailDTO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatchIds(List<Long> ids) {
        accountInoutDetailMapper.deleteByBatch(ids);
    }

    @Override
    public int insert(AccountInoutDetail accountInoutDetail) {
        if (Objects.isNull(accountInoutDetail.getId())){
            accountInoutDetail.setId(SnowflakeUtils.generateSnowflakeId());
        }
        Date date= DateTimeUtil.getUTCDate();
        accountInoutDetail.setCreateTime(date);
        accountInoutDetail.setUpdateTime(date);
        return accountInoutDetailMapper.insert(accountInoutDetail);
    }



    @Override
    public void insertBatch(List<AccountInoutDetail> accountInoutDetailList) {
        if (accountInoutDetailList == null || accountInoutDetailList.isEmpty()) {
            return;
        }
        Date date= DateTimeUtil.getUTCDate();
        for (AccountInoutDetail detail : accountInoutDetailList) {
            detail.setId(snowflakeId());
            detail.setCreateTime(date);
            detail.setUpdateTime(date);
        }
        accountInoutDetailMapper.insertBatch(accountInoutDetailList);
    }

    @Override
    public void generateAndSaveOne(Long accountId, String busTradeNo, AccountInOutTypeEnum inOutType, TradeTypeEnum tradeType, BigDecimal flowAmount) {
        AccountInoutDetail inoutDetail = this.generateOne(accountId, busTradeNo, inOutType, tradeType, flowAmount);
        if (inoutDetail == null) return;
        this.save(inoutDetail);
    }

    @Override
    public AccountInoutDetail generateOne(Long accountId, String busTradeNo, AccountInOutTypeEnum inOutType, TradeTypeEnum tradeType, BigDecimal flowAmount) {
        // 入参校验
        if (Objects.isNull(inOutType) || Objects.isNull(tradeType) || Objects.isNull(flowAmount) || flowAmount.compareTo(BigDecimal.ZERO) < 0) {
            log.error("入参有误！生成账户收支明细失败！");
            throw new BaseException(SourceErrorType.SERVICE);
        }
        // 通过账户id查询账户信息
        AccountInfo accountInfo = accountInfoService.getById(accountId);
        if (Objects.isNull(accountInfo)) {
            log.error("服务商账户{}不存在！生成账户收支明细失败！", accountId);
            throw new BaseException(SourceErrorType.SERVICE);
        }
        AccountInoutDetail inoutDetail = new AccountInoutDetail();
        inoutDetail.setAccountId(accountId);
        // 原payId字段改为busTradeNo
        inoutDetail.setBusTradeNo(busTradeNo);
        inoutDetail.setAccountName(accountInfo.getName());
        inoutDetail.setInOutType(inOutType.getInOutType());
        inoutDetail.setTradeType(tradeType.getTradeType());
        inoutDetail.setAmount(flowAmount);
        inoutDetail.setBalance(accountInfo.getBalance());
        inoutDetail.setCurrency(accountInfo.getCurrency());
        return inoutDetail;
    }

    @Override
    @Transactional
    public void generateAndSaveBatch(List<ServiceProviderProfitDO> serviceProviderProfitDOs, List<ProfitSharingDetail> profitSharingDetailList, AccountInOutTypeEnum inOutTypeEnum, TradeTypeEnum tradeTypeEnum) {
        // 入参校验
        if (CollectionUtils.isEmpty(serviceProviderProfitDOs) || Objects.isNull(inOutTypeEnum) || Objects.isNull(tradeTypeEnum)) {
            log.error("入参有误！生成账户收支明细失败！");
            throw new BaseException(SourceErrorType.SERVICE);
        }
        // 生成账户收支明细
        List<AccountInoutDetail> inoutDetails = new ArrayList<>(serviceProviderProfitDOs.size());
        Map<Long, Long> serviceProviderProfitDetailMap = profitSharingDetailList.stream().collect(Collectors.toMap(ProfitSharingDetail::getEntId, ProfitSharingDetail::getId, (k, v) -> k));
        for (ServiceProviderProfitDO profitDO : serviceProviderProfitDOs) {
            Long accountId = profitDO.getAccountId();
            BigDecimal profit = profitDO.getProfit();
            // 获取分账单号
            Long profitSharingId = serviceProviderProfitDetailMap.get(profitDO.getServiceProviderId());
            AccountInoutDetail inoutDetail = this.generateOne(accountId, String.valueOf(profitSharingId), inOutTypeEnum, tradeTypeEnum, profit);
            inoutDetails.add(inoutDetail);
        }
        this.saveBatch(inoutDetails);
    }

    @Override
    public BigDecimal countAccruingAmount(String currency) {
        return accountInoutDetailMapper.countAccruingAmount(currency);
    }

    @Transactional(rollbackFor = Exception.class)
    public int generateIncomeDetailsAndMoneyOpt(RemoteAccountInoutDetailAndMoney detailsAndMoneyOpt) {
        int accountMark = 0;
        Integer inOutType = detailsAndMoneyOpt.getRemoteAccountInoutDetail().getInOutType();
        if (Objects.isNull(inOutType)){
            log.error("InOutType收支类型不能为空");
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (inOutType.equals(ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN)) {
            AccountInfoDTO accountInfoDTO = new AccountInfoDTO();
            accountInfoDTO.setId(detailsAndMoneyOpt.getAccountId());
            accountMark = accountInfoService.addBalance(accountInfoDTO, detailsAndMoneyOpt.getAmount());
        } else if (inOutType.equals(ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT)) {
            accountMark = accountInfoService.subBalance(detailsAndMoneyOpt.getAccountId(), detailsAndMoneyOpt.getAmount());
        }

        AccountInoutDetail inoutDetail = new AccountInoutDetail();
        BeanUtils.copyProperties(detailsAndMoneyOpt.getRemoteAccountInoutDetail(), inoutDetail);
//        Date date= DateTimeUtil.getUTCDate();
//        inoutDetail.setCreateTime(date);
//        inoutDetail.setUpdateTime(date);
        inoutDetail.setAmount(inoutDetail.getAmount().setScale(2, RoundingMode.HALF_UP));
        inoutDetail.setBalance(inoutDetail.getBalance().setScale(2, RoundingMode.HALF_UP));
        int insert = accountInoutDetailMapper.insert(inoutDetail);
        if (accountMark > 0 && insert > 0) {
            return 1;
        }
        log.error("账户金额操作失败或收支明细生成失败");
        throw new BaseException(SourceErrorType.SERVICE);
    }

    @Override
    public FreezeAccountBalanceDetail getFreezeAccountBalanceDetail(Long accountId) {
        return accountInoutDetailMapper.getFreezeAccountBalanceDetail(accountId);
    }
}
