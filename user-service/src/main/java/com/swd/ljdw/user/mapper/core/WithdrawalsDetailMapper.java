package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetail;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetailListDTO;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetailQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 提现明细表 Mapper 接口
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Mapper
public interface WithdrawalsDetailMapper extends BaseMapper<WithdrawalsDetail> {

    /**
     * 提现明细分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param withdrawalsDetailQueryDTO 实例类
     * @return page
     */
    List<WithdrawalsDetailListDTO> selectPage(WithdrawalsDetailQueryDTO withdrawalsDetailQueryDTO);

    /**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param withdrawalsDetailQueryDTO 实例类
     * @return page
     */
    Long selectPageCount(@Param("param") WithdrawalsDetailQueryDTO withdrawalsDetailQueryDTO);

    /**
     * 提现明细查询，这里传输的实体时po，根据需要自行修改
     *
     * @param withdrawalsDetailQueryDTO 实例类
     * @return page
     */
    List<WithdrawalsDetailListDTO> selectList(@Param("param") WithdrawalsDetailQueryDTO withdrawalsDetailQueryDTO);


    /**
     * 获取合计提现金额：当前账户所有提现成功的总额，不包括提现中、提现失败和退汇的金额。
     * @param accountId 可用账户id
     * @param startTime 开始日期
     * @param endTime 结束日期
     * @param type 类型（1企业账号，2个人账号）
     * @param busTradeNo 业务订单号
     * @return
     */
    BigDecimal getWithdrawalsTotalAmount(@Param("accountId") Long accountId,
                                         @Param("startTime") String startTime,
                                         @Param("endTime") String endTime,
                                         @Param("type") Integer type,
                                         @Param("busTradeNo") String busTradeNo);

    BigDecimal getWithdrawalsTotalAmountByDate(Long accountId, String startTime, String endTime);


    WithdrawalsDetail selectByOrderId(String orderId);

    WithdrawalsDetail selectBybusTradeNo(String busTradeNo);

    WithdrawalsDetail selectByOrderIdAndStatus(@Param("orderId")String orderId,
                                               @Param("status")Integer status);

    List<WithdrawalsDetail> listWithdrawalsDetailByTimeRange(String startTime, String endTime, Integer status);
}
