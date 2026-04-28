package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.Package.OrderRelate;
import org.apache.ibatis.annotations.Mapper;

/**
 *  Mapper 接口
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Mapper
public interface OrderRelateMapper extends BaseMapper<OrderRelate> {
    /**
     * 获取未发货的订单数
     * @param orderId
     * @return
     */
    Long selectNoShipOrder(Long orderId);
}
