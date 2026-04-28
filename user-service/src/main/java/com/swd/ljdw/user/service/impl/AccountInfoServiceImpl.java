package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.user.entity.pojo.profit.AccountBalanceVO;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfo;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfoDTO;
import com.swd.ljdw.user.entity.pojo.profit.ServiceProviderProfitDO;
import com.swd.ljdw.user.enums.AccountTypeEnum;
import com.swd.ljdw.user.mapper.core.AccountInfoMapper;
import com.swd.ljdw.user.service.IAccountInfoService;
import com.swd.ljdw.user.util.RedissonUtils;
import com.swd.ljdw.user.util.validator.ValidatorUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
public class AccountInfoServiceImpl extends ServiceImpl<AccountInfoMapper, AccountInfo> implements IAccountInfoService {
    /**
     * mapper接口
     */
    @Autowired
    private  AccountInfoMapper accountInfoMapper;
    @Autowired
    private RedissonUtils redissonUtils;

    /**
     * 雪花算法
     *
     * @return the string
     */
    private  Long snowflakeId(){
        return SnowFlakeComponent.getInstance().nextId();
    }

    @Override
    public List<AccountInfoDTO> selectAccountByServiceProviderId(long entId) {
        return accountInfoMapper.selectAccountByServiceProviderId(entId);
    }

    @Override
    public List<AccountInfoDTO> selectAccountByServiceProviderId(long entId,String currency) {
        return accountInfoMapper.selectByServiceProviderIdAndCurrency(entId,currency);
    }

    @Override
    public PageVO<AccountInfoDTO> selectPage(int pageNo, int pageSize, AccountInfo accountInfo) {
        int offset = (pageNo-1)*pageSize;
        List<AccountInfoDTO> list = accountInfoMapper.selectPage(offset, pageSize, accountInfo);
        Long total = accountInfoMapper.selectPageCount(accountInfo);
        PageVO<AccountInfoDTO> pageVO = new PageVO<>();
        pageVO.setData(list);
        pageVO.setTotal(total);
        return pageVO;
    }

    @Override
    public AccountInfoDTO selectById(Long id) {
        AccountInfo accountInfo = accountInfoMapper.selectById(id);
        return BeanUtil.copyProperties(accountInfo, AccountInfoDTO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatchIds(List<Long> ids) {
        accountInfoMapper.updateStatusByBatch(ProfitSharingConstant.ACCOUNT_STATUS_DISABLE,ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(AccountInfo accountInfo) {
        accountInfo.setId(snowflakeId());
        Date date = new Date();
        accountInfo.setCreateTime(date);
        accountInfo.setUpdateTime(date);
        return accountInfoMapper.insert(accountInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(AccountInfo accountInfo) {
        accountInfo.setUpdateTime(new Date());
        return accountInfoMapper.update(accountInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertBatch(List<AccountInfo> accountInfoList) {
        if(CollUtil.isEmpty(accountInfoList)){
            return;
        }
        Date date = DateTimeUtil.getUTCDate();
        for (AccountInfo info:accountInfoList){
            info.setId(snowflakeId());
            info.setCreateTime(date);
            info.setUpdateTime(date);
        }
        accountInfoMapper.insertBatch(accountInfoList);
    }

    @Override
    public List<AccountBalanceVO> selectBalanceSum(List<Long> serviceProviderIds, String currency){
        List<AccountBalanceVO> accountBalanceVOS = accountInfoMapper.selectBalanceSum(serviceProviderIds, currency);
        if(CollUtil.isNotEmpty(accountBalanceVOS)){
            accountBalanceVOS.forEach(e->e.setCurrency(currency));
        }
        return accountBalanceVOS;
    }

    @Override
    public AccountInfoDTO selectProfitAccount(Long entId, String currency, AccountTypeEnum accountTypeAvailable) {
        if (Objects.isNull(entId) || Boolean.FALSE.equals(ValidatorUtils.isValidCurrency(currency))) {
            return new AccountInfoDTO();
        }
        Integer accountType = Objects.isNull(accountTypeAvailable) ? AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE.getAccountType() : accountTypeAvailable.getAccountType();
        return accountInfoMapper.selectProfitAccount(entId, currency, accountType);
    }

    @Override
    public int addBalance(AccountInfoDTO accountInfo, BigDecimal amount) {
        if (Objects.isNull(accountInfo) || Objects.isNull(amount) || amount.compareTo(BigDecimal.ZERO) < 0) {
            return -1;
        }
        return accountInfoMapper.addBalance(accountInfo.getId(), amount, DateTimeUtil.getUTCDate());
    }

    @Override
    public List<AccountInfoDTO> selectProfitAccountBatch(Collection<Long> serviceProviderIds, String currency, AccountTypeEnum accountTypeAvailable) {
        if (CollectionUtils.isEmpty(serviceProviderIds) || Boolean.FALSE.equals(ValidatorUtils.isValidCurrency(currency))) {
            return Collections.emptyList();
        }
        Integer accountType = Objects.isNull(accountTypeAvailable) ? AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE.getAccountType() : accountTypeAvailable.getAccountType();
        return accountInfoMapper.selectProfitAccountBatch(serviceProviderIds, currency, accountType);
    }

    @Override
    @Transactional
    public int addBalanceBatch(List<ServiceProviderProfitDO> serviceProviderProfitDOs) {
        if (CollectionUtils.isEmpty(serviceProviderProfitDOs)) {
            return -1;
        }
        int alert = 0;
        for (ServiceProviderProfitDO profitDO : serviceProviderProfitDOs) {
            Long accountId = profitDO.getAccountId();
            BigDecimal profit = profitDO.getProfit();
            try {
                getLock(profitDO.getServiceProviderId());
                int addBalance = accountInfoMapper.addBalance(accountId, profit, DateTimeUtil.getUTCDate());
                alert += addBalance;
            } finally {
                unLock(profitDO.getServiceProviderId());
            }
        }
        return alert;
    }

    @Override
    public int subBalance(Long accountId, BigDecimal amount) {
        if (Objects.isNull(accountId) || Objects.isNull(amount) || amount.compareTo(BigDecimal.ZERO) < 0) {
            return -1;
        }
        return accountInfoMapper.subBalance(accountId, amount, DateTimeUtil.getUTCDate());
    }

    @Override
    public BigDecimal countTotalBalance(String currency) {
        return accountInfoMapper.countTotalBalance(currency);
    }

    @Override
    public AccountInfoDTO getFreezeAccount(Long entId, String currency) {
        LambdaQueryWrapper<AccountInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AccountInfo::getEntId, entId)
                .eq(AccountInfo::getCurrency, currency)
                .eq(AccountInfo::getAccountType, 1)
                .eq(AccountInfo::getDeleted, 0);
        AccountInfo accountInfo = accountInfoMapper.selectOne(queryWrapper);
        return BeanUtil.copyProperties(accountInfo, AccountInfoDTO.class);
    }

    @Override
    public boolean isNotEmpty(Long entId) {
        Integer count = accountInfoMapper.countAccountNotEmpty(entId);
        return Objects.nonNull(count) && count > 0;
    }

    public void getLock(Long accountId) {
        String lockKey = RedisConstant.WITHDRAW_LOCK_PREFIX + accountId;
        Boolean lockFlag = redissonUtils.tryLockWithDog(lockKey);
        while (!lockFlag) {
            //  尝试重新获取锁
            log.info("获取锁失败，重新获取锁：{}", lockKey);
            lockFlag = redissonUtils.tryLockWithDog(lockKey);
        }
    }

    public void unLock(Long accountId) {
        String lockKey = RedisConstant.WITHDRAW_LOCK_PREFIX + accountId;
        redissonUtils.unlock(lockKey);
    }
}
