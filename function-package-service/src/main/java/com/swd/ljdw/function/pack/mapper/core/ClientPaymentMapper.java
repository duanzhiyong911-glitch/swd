package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientPayment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/12 11:38
 */
@Mapper
public interface ClientPaymentMapper extends BaseMapper<ClientPayment> {
    void insertData(ClientPayment clientPayment);

    ClientPayment selectByOutTradeNo(String outTradeNo);

    int updatePayStatus(@Param("beforeStatus") Integer status,
                        @Param("afterStatus")Integer payStatus,
                        @Param("tradeNo")String tradeNo,
                        @Param("outTradeNo")String outTradeNo,
                        @Param("date")Date date);

    Integer selectPayStatusByBusTradeNo(String busTradeNo);

    ClientPayment selectByPayId(Long payId);

    String queryBusTradeNoByOutTradeNo(String outTradeNo);

    Integer getPayStatus(String busTradeNo);

    String queryServiceBusTradeNoByOutTradeNo(String outTradeNo);
}

