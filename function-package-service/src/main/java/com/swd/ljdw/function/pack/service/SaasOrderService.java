package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.function.pack.*;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.dto.order.SaasOrderCalcAmountDTO;
import com.swd.ljdw.function.pack.entity.dto.order.SaasOrderListQueryDTO;
import com.swd.ljdw.function.pack.entity.dto.order.BasePayOrderDTO;
import com.swd.ljdw.function.pack.entity.dto.order.SaasOrderPreviewDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.vo.order.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author zcone
 */
public interface SaasOrderService extends IService<SaasOrder> {

    /**
     * 创建支付订单
     * @param payOrderDTO 支付订单入参
     * @param tokenUser 登录用户
     * @return SaasPayOrderVO
     */
    BasePayOrderVO generatePayOrders(BasePayOrderDTO payOrderDTO, TokenUser tokenUser);

    /**
     * 更新订单状态和发货状态
     * @param orderId 订单id
     * @param status 订单状态
     * @param isShip 是否发货
     */
    void updateOrderStatus(Long orderId, Integer status, Integer isShip);

    /**
     * 更新订单补发货状态
     * @param orderId 订单id
     */
    void updateReShip(Long orderId);

    /**
     * 订单预览
     * @param orderPreviewDTO 订单预览入参
     * @return SaasOrderPreviewVO
     */
    SaasOrderPreviewVO orderPreview(SaasOrderPreviewDTO orderPreviewDTO);

    /**
     * 计算订单金额
     * @param orderCalcAmountDTO 订单计算金额入参
     * @return SaasOrderCalcAmountVO
     */
    SaasOrderCalcAmountVO calcOrderTotalAmount(SaasOrderCalcAmountDTO orderCalcAmountDTO);

    /**
     * 计算Sim卡金额
     * @param carBatchId 车辆批次id
     * @param operateType 操作类型
     * @return SaasSimCardCalcAmountVO
     */
    SaasSimCardCalcAmountVO calcSimCardAmount(Long carBatchId, Integer operateType);

    /**
     * 订单管理列表查询
     * @param queryDTO 查询dto
     * @return SaasOrderListVO
     */
    IPage<SaasOrderListVO> getList(SaasOrderListQueryDTO queryDTO);

    /**
     * 订单管理列表导出
     * @param queryDTO 查询dto
     */
    void exportList(SaasOrderListQueryDTO queryDTO, Integer timeZoneSecond, String lang, HttpServletResponse response);

    /**
     * 查询订单详情（根据orderId或者busTradeNo查询）
     * @param orderId 订单id
     * @param busTradeNo 业务订单号
     * @return SaasOrderDetailVO
     */
    SaasOrderDetailVO getOrderDetail(Long orderId,String busTradeNo);

    /**
     * 查询续费的设备id列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 设备id列表
     */
    List<String> getRenewalImeiList(String startTime, String endTime);

    RemoteSaasOrderResDto getOrder(Long batchId, List<Integer> operateTypeList);

    /**
     * 根据订单id列表批量查询订单信息
     *
     * @param orderIdList 订单id列表
     * @return 订单信息列表
     */
    List<RemoteSaasOrderResDto> getOrderListByOrderIds( List<Long> orderIdList);

    RemoteSaasOrderResDto getOrderByBusTradeNo(String busTradeNo);

    Long getCarBatchDeviceCount(Long carBatchId);

    void cancelOrder(Long orderId, String busTradeNo);
    
    BasePayOrderVO getUnPaidOrderDetail(String busTradeNo);

    List<RemoteSaasOrderDetailResDto> getListByBusTradeNoList(List<String> busTradeNoList);

    List<RemoteRenewalCountForSaleArchive> getRenewalSaleArchiveList(String beginOfMonth, String endOfDate);

    /**
     * 统计订单已续费设备数量
     * @param reqDto 统计订单已续费设备数量入参
     * @return 统计订单已续费设备数量出参
     */
    RemoteSummaryOrderDeviceVo summaryOrderRenewedDeviceCount (RemoteSummaryOrderDeviceReqDto reqDto);
}
