package com.swd.ljdw.user.mapper.core;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.pojo.profit.AccountInoutDetail;
import com.swd.ljdw.user.entity.pojo.profit.AccountInoutDetailDTO;
import com.swd.ljdw.user.entity.pojo.profit.FreezeAccountBalanceDetail;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Mapper 接口
 *
 * @author : hugc
 * @version 1.0
 * @since 2023-01-26
 */
public interface AccountInoutDetailMapper extends BaseMapper<AccountInoutDetail> {
    /**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param offset    偏移量
     * @param pageSize  行数
     * @param accountIds 账户id列表
     * @param busTradeNo 业务订单号
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @param inOutType 收入or支出
     * @param tradeType 交易类型：可用账户：0 收入-分账；1 支出-提现；2 收入-线下分账；3 支出-线下提现；4 支出-提现手续费；
     *                  5 收入-退汇；6 收入-提现手续费；7 支出-线下分账；8 收入-提现到账；9 收入-套餐赠送；20 支出-套餐赠
     *                  冻结账户：10 收入-提现冻结；11 收入-提现手续费冻结；12 支出-提现到账解冻；13 支出-提现失败解冻；
     *                  14 支出-提现到账手续费解冻；15 支出-提现失败手续费解冻；
     * @return page
     */
    List<AccountInoutDetailDTO> selectPageComplex(@Param("offset") int offset, @Param("pageSize") int pageSize, @Param("ids") List<Long> accountIds,
                                                  @Param("busTradeNo") String busTradeNo,
                                                  @Param("beginTime") Date beginTime, @Param("endTime") Date endTime, @Param("inOutType") Integer inOutType, @Param("tradeType") Integer tradeType);

    /**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param accountIds 账户id
     * @param busTradeNo 业务订单号
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @param inOutType 收入or支出
     * @param tradeType 交易类型：可用账户：0 收入-分账；1 支出-提现；2 线下分账；3 线下提现；4 支出-提现手续费；5 收入-退汇；
     *                  6 收入-手续费；7 支出-线下分账；8 收入-提现到账；9 收入-套餐赠送；20 支出-套餐赠送
     *                  冻结账户：10 收入-提现冻结；11 收入-提现手续费冻结；12 支出-提现到账解冻；13 支出-提现失败解冻；
     *                  14 支出-提现到账手续费解冻； 15 支出-提现失败手续费解冻；
     * @return page
     */
    Long selectPageCount(@Param("ids") List<Long> accountIds,@Param("busTradeNo") String busTradeNo,
                         @Param("beginTime") Date beginTime, @Param("endTime") Date endTime, @Param("inOutType") Integer inOutType, @Param("tradeType") Integer tradeType);

    /**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param accountIds 账户id
     * @param busTradeNo 业务订单号
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @param inOutType 收入or支出
     * @param tradeType 交易类型：可用账户：0 收入-分账；1 支出-提现；2 线下分账；3 线下提现；4 支出-提现手续费；5 收入-退汇；
     *                  6 收入-手续费；7 支出-线下分账；8 收入-提现到账；9 收入-套餐赠送；20 支出-套餐赠送
     *                  冻结账户：10 收入-提现冻结；11 收入-提现手续费冻结；12 支出-提现到账解冻；13 支出-提现失败解冻；
     *                  14 支出-提现到账手续费解冻； 15 支出-提现失败手续费解冻；
     *                  * @return page
     */
    List<AccountInoutDetailDTO> selectAccountInoutDetailList(@Param("ids") List<Long> accountIds, @Param("busTradeNo") String busTradeNo,
                                           @Param("beginTime") Date beginTime, @Param("endTime") Date endTime, @Param("inOutType") Integer inOutType, @Param("tradeType") Integer tradeType);
//
//    /**
//     * 根据主键查询
//     *
//     * @param id 主键id
//     * @return AccountInoutDetail 对象
//     */
//    AccountInoutDetailDTO selectById(Long id);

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
     * @param list 对象列表
     */
    @Deprecated
    void insertBatch(List<AccountInoutDetail> list);

    /**
     * 批量删除
     *
     * @param ids 删除的id列表
     */
    void deleteByBatch(@Param("ids") List<Long> ids);

    /**
     * 根据主键查询
     *
     * @param accountId 账户id
     * @return AccountInoutDetail 对象
     */
    AccountInoutDetailDTO selectTopByAccountId(Long accountId);

    /**
     * 查询累计分账-所有服务商账户分账之和
     * @param currency
     * @return
     */
    BigDecimal countAccruingAmount(String currency);

    /**
     * 查询冻结分账明细 冻结分账金额、冻结提现金额
     * @param accountId
     * @return
     */
    FreezeAccountBalanceDetail getFreezeAccountBalanceDetail(Long accountId);
}
