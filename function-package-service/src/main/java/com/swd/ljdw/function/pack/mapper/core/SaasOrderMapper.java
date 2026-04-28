package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.pojo.function.pack.RemoteRenewalCountForSaleArchive;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;
import com.swd.ljdw.function.pack.entity.dto.order.SaasOrderListQueryDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.vo.order.SaasOrderDetailVO;
import com.swd.ljdw.function.pack.entity.vo.order.SaasOrderListVO;
import com.swd.ljdw.function.pack.entity.vo.order.SummaryOrderDeviceVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface SaasOrderMapper extends BaseMapper<SaasOrder> {

    /**
     * 订单管理列表 分页查询
     * @param queryDTO 查询dto
     * @return SaasOrderListVO
     */
    IPage<SaasOrderListVO> getSaasOrderListPage(IPage page, @Param("queryDTO") SaasOrderListQueryDTO queryDTO);

    /**
     * 订单管理列表 不分页查询
     * @param queryDTO 查询dto
     * @return SaasOrderListVO
     */
    List<SaasOrderListVO> getSaasOrderList(@Param("queryDTO") SaasOrderListQueryDTO queryDTO);

    /**
     * 查询订单详情
     * @param orderId 订单id
     * @param busTradeNo 业务订单号
     * @return SaasOrderDetailVO
     */
    SaasOrderDetailVO getOrderDetail(@Param("orderId") Long orderId,@Param("busTradeNo") String busTradeNo);

    /**
     * 查询续费的设备id列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 设备id列表
     */
    List<String> getRenewalImeiList(@Param("startTime") String startTime, @Param("endTime") String endTime);

    RemoteSaasOrderResDto getOrder(@Param("batchId") Long batchId, @Param("operateTypeList") List<Integer> operateTypeList);

    /**
     * 根据订单id列表批量查询订单信息
     *
     * @param orderIdList 订单id列表
     * @return 订单信息列表
     */
    List<RemoteSaasOrderResDto> getOrderListByOrderIds(@Param("orderIdList") List<Long> orderIdList);

    RemoteSaasOrderResDto getOrderByBusTradeNo(@Param("busTradeNo") String busTradeNo);

    List<SaasOrder> getListByBusTradeNoList(@Param("busTradeNoList") List<String> busTradeNoList);

    List<RemoteRenewalCountForSaleArchive> getRenewalSaleArchiveList(@Param("beginOfMonth") String beginOfMonth, @Param("endOfDate") String endOfDate);

	List<String> summaryOrderDeviceByRange (@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    List<SummaryOrderDeviceVo> summaryOrderDeviceByRangeWithGroupByEntIds (@Param ("entIds") List<Long> entIds, @Param ("beginTime") String beginTime, @Param ("endTime") String endTime);
}
