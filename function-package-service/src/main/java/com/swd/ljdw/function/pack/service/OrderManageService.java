package com.swd.ljdw.function.pack.service;

import com.swd.ljdw.function.pack.entity.dto.mid.GetOrderListDTO;
import com.swd.ljdw.function.pack.entity.vo.GetOrderListVo;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName OrderManageService
 * @Author wuyz
 * @Date 2022/11/17 16:22
 **/
public interface OrderManageService {
    /**
     * 订单管理-获取订单列表 web
     * @param getOrderListDTO
     * @return
     */
    List<GetOrderListVo> getOrderList(GetOrderListDTO getOrderListDTO);

    BigDecimal calcOrderTotalAccount(GetOrderListDTO getOrderListDTO);


    Integer getOrderListCount(GetOrderListDTO getOrderListDTO);

    /**
     * 获取累计收入-累计收入统计系统内所有已完成订单的实收金额之和，不受搜索条件限制，且只有管理员可以查看该字段
     * @return
     */
    BigDecimal calcTotalIncome();

}
