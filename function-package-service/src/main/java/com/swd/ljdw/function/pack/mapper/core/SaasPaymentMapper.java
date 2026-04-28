package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.po.SaasPayment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author zcone
 */
@Mapper
public interface SaasPaymentMapper extends BaseMapper<SaasPayment> {

    Integer getPayStatus(@Param("busTradeNo") String busTradeNo);

    String queryBusTradeNoByOutTradeNo(@Param("outTradeNo") String outTradeNo);

}
