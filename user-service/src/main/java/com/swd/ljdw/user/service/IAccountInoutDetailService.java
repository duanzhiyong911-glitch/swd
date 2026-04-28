package com.swd.ljdw.user.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoney;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.enums.AccountInOutTypeEnum;
import com.swd.ljdw.user.enums.TradeTypeEnum;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * IAccountInoutDetailService :  服务接口
 *
 * @author : hugc
 * @version 1.0
 * @since 2023-01-26
 */
public interface IAccountInoutDetailService extends IService<AccountInoutDetail> {
    /**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param pageNo    页码
     * @param pageSize  行数
     * @param busTradeNo 业务订单号
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @param inOutType 收入or支出
     * @param tradeType 交易类型：可用账户：0 收入-分账；1 支出-提现；2 线下分账；3 线下提现；4 支出-提现手续费；5 收入-退汇；
     *                  6 收入-手续费；7 支出-线下分账；8 收入-提现到账；9 收入-套餐赠送；20 支出-套餐赠送
     *                  冻结账户：10 收入-提现冻结；11 收入-提现手续费冻结；12 支出-提现到账解冻；13 支出-提现失败解冻；
     *                  14 支出-提现到账手续费解冻； 15 支出-提现失败手续费解冻；     * @return page
     */
    PageVO<AccountInoutDetailDTO> selectPage(int pageNo, int pageSize, List<Long> accountIds, String busTradeNo,
                                             Date beginTime, Date endTime, Integer inOutType, Integer tradeType);

    /**
     * 分页列表
     *
     * @param payId  分账信息id
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @param inOutType 收入or支出
     * @return page
     */
    List<AccountInoutDetailDTO> selectList(List<Long> accountIds, String busTradeNo, Date beginTime, Date endTime, Integer inOutType, Integer tradeType);

    /**
     * 根据主键查询
     *
     * @param id 主键id
     * @return AccountInoutDetail 对象
     */
    @Deprecated
    AccountInoutDetailDTO selectById(Long id);


    /**
     * 批量删除
     *
     * @param ids 主键id列表
     */
    void deleteBatchIds(List<Long> ids);

    /**
     * 插入记录
     *
     * @param accountInoutDetail 对象
     * @return int
     */
    @Deprecated
    int insert(AccountInoutDetail accountInoutDetail);

    /**
     * 批量插入
     *
     * @param accountInoutDetailList 对象列表
     */
    @Deprecated
    void insertBatch(List<AccountInoutDetail> accountInoutDetailList);

    /**
     * 生成并记录账户收支流水
     * @param accountId     账户id
     * @param busTradeNo    业务订单号
     * @param inOutType     收支类型
     * @param tradeType     交易类型
     * @param flowAmount    流水金额
     */
    void generateAndSaveOne(Long accountId, String busTradeNo, AccountInOutTypeEnum inOutType, TradeTypeEnum tradeType, BigDecimal flowAmount);

    /**
     * 生成账户收支流水
     * @param accountId     账户id
     * @param busTradeNo    业务订单号
     * @param inOutType     收支类型
     * @param tradeType     交易类型
     * @param flowAmount    流水金额
     */
    AccountInoutDetail generateOne(Long accountId, String busTradeNo, AccountInOutTypeEnum inOutType, TradeTypeEnum tradeType, BigDecimal flowAmount);

    /**
     * 批量生成并记录账户收支流水
     * @param serviceProviderProfitDOs  服务商账户信息
     * @param profitSharingDetailList                   订单id
     * @param inOutTypeEnum             收入类型
     * @param tradeTypeEnum             交易类型
     */
    void generateAndSaveBatch(List<ServiceProviderProfitDO> serviceProviderProfitDOs, List<ProfitSharingDetail> profitSharingDetailList, AccountInOutTypeEnum inOutTypeEnum, TradeTypeEnum tradeTypeEnum);

    /**
     * 查询累计分账-所有服务商账户分账之和
     * @param currency
     * @return
     */
    BigDecimal countAccruingAmount(String currency);

    /**
     *
     * @param detailsAndMoneyOpt
     * @return
     */
    int generateIncomeDetailsAndMoneyOpt(RemoteAccountInoutDetailAndMoney detailsAndMoneyOpt);

    /**
     * 查询冻结分账明细 冻结分账金额、冻结提现金额
     * @param accountId
     * @return
     */
    FreezeAccountBalanceDetail getFreezeAccountBalanceDetail(Long accountId);

}
