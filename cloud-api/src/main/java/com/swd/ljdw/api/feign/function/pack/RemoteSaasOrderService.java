package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteGetSaasOrderReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteRenewalCountForSaleArchive;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderDetailResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author Jaffer
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteSaasOrderService.PATH)
public interface RemoteSaasOrderService {
    String PATH = "/saas/order";

    /**
     * 查询续费的设备id列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 设备id列表
     */
    @GetMapping("/getRenewalImeiList")
    JsonResult<List<String>> getRenewalImeiList(@RequestParam("startTime") String startTime, @RequestParam("endTime") String endTime);

    @PostMapping("/getOrder")
    JsonResult<RemoteSaasOrderResDto> getOrder(@RequestBody RemoteGetSaasOrderReqDto reqDto);

    /**
     * 根据订单Id列表、业务订单号(非必填)批量查询订单信息
     *
     * @param orderIdList 订单id列表
     * @return 订单信息列表
     */
    @PostMapping("/getOrderListByOrderIds")
    JsonResult<List<RemoteSaasOrderResDto>> getOrderListByOrderIds(@RequestParam("orderIdList") List<Long> orderIdList);

    @GetMapping("/getOrderByBusTradeNo")
    JsonResult<RemoteSaasOrderResDto> getOrderByBusTradeNo(@RequestParam("busTradeNo") String busTradeNo);

    @GetMapping("/getCarBatchDeviceCount")
    JsonResult<Long> getCarBatchDeviceCount(@RequestParam("carBatchId") Long carBatchId);

    @PostMapping("/getListByBusTradeNoList")
    JsonResult<List<RemoteSaasOrderDetailResDto>> getListByBusTradeNoList(@RequestBody List<String> busTradeNoList);

    @GetMapping("/getRenewalSaleArchiveList")
    JsonResult<List<RemoteRenewalCountForSaleArchive>> getRenewalSaleArchiveList(@RequestParam("beginOfMonth") String beginOfMonth, @RequestParam("endOfDate") String endOfDate);
}
