package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ServiceProviderOrderDetailDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ServiceProviderOrderListDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ServiceProviderOrderQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 *  Mapper 接口
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Mapper
public interface ClientServiceProviderOrderMapper extends BaseMapper<ClientServiceProviderOrder> {

    /**
     * 分页查询服务商订单列表
     * @param queryDTO
     * @return
     */
    List<ServiceProviderOrderListDTO> listOrderPage(@Param("param") ServiceProviderOrderQueryDTO queryDTO);

    /**
     * 查询总数
     * @param queryDTO
     * @return
     */
    Integer countOrder(@Param("param") ServiceProviderOrderQueryDTO queryDTO);

    /**
     * 查询合计金额
     * @param queryDTO
     * @return
     */
    BigDecimal calcOrderTotalAccount(@Param("param") ServiceProviderOrderQueryDTO queryDTO);

    /**
     * 根据服务商id查询详情
     * @param id
     * @return
     */
    ServiceProviderOrderDetailDTO getDetailById(String id);

    /**
     * 查询服务商订单列表
     * @param queryDTO
     * @return
     */
    List<ServiceProviderOrderListDTO> listOrder(@Param("param") ServiceProviderOrderQueryDTO queryDTO);

    /**
     * 需要补发货的订单
     * @return
     */
    List<String> queryCompensateOrder();

    /**
     * 获取正在发货中的服务商订单
     * @return
     */
    List<Long> queryShippingOrder();
}
