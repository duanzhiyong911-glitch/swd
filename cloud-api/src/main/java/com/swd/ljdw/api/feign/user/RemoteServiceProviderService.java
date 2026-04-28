package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.serviceProvider.RemoteServiceProvider;
import com.swd.ljdw.api.pojo.user.serviceProvider.RemoteServiceProviderCarInfo;
import com.swd.ljdw.api.pojo.user.serviceProvider.RemoteServiceProviderDTO;
import com.swd.ljdw.api.pojo.user.serviceProvider.RemoteTreeServiceProvider;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteServiceProviderService.PATH)
public interface RemoteServiceProviderService {

    String PATH = "/toClient/serviceProvider";

    @GetMapping("/getLinkById")
    JsonResult<List<RemoteServiceProviderDTO>> getLinkById(@RequestParam("id") Long id);

    @GetMapping("/getLinkByIdWithPlatform")
    JsonResult<List<RemoteServiceProviderDTO>> getLinkByIdWithPlatform(@RequestParam("id") Long id);

    @GetMapping("/selectByBisUserId")
    JsonResult<RemoteServiceProviderDTO> selectByBisUserId(@RequestParam("bisUserId") Long bisUserId);

    @GetMapping("/getServiceProviderSubordinate")
    JsonResult<List<Long>> getServiceProviderSubordinate(@RequestParam("bisUserId") Long bisUserId);

//    @GetMapping("/selectChildStructureById")
//    JsonResult<List<RemoteTreeServiceProvider>> selectChildStructureById(@RequestParam("targetServiceProviderId") Long targetServiceProviderId, @RequestParam("userId") Long userId);

    @GetMapping("/getByServiceProviderId")
    JsonResult<RemoteServiceProviderDTO> getByServiceProviderId(@RequestParam("serviceProviderId") Long serviceProviderId);

    @GetMapping("/getServiceProviderByImei")
    JsonResult<RemoteServiceProviderDTO> getServiceProviderByImei(@RequestParam("imei") String imei);

    /**
     * 根据设备id集合获取服务商信息
     * @param carIds 设备id集合
     */
    @GetMapping("/getServiceProviderInfoByCarIds")
    JsonResult<List<RemoteServiceProvider>> getServiceProviderInfoByCarIds(@RequestParam("carIds") List<Long> carIds);

    /**
     * 根据设备id获取服务商信息
     * @param carId 设备id
     */
    @GetMapping("/getServiceProviderInfoByCarId")
    JsonResult<RemoteServiceProvider> getServiceProviderInfoByCarId(@RequestParam("carId") Long carId);

    /**
     * 根据设备id集合获取服务商信息
     * @param carIds
     * @return
     */
    @GetMapping("/getServiceProviderAndCarInfoByCarIds")
    JsonResult<List<RemoteServiceProviderCarInfo>> getServiceProviderAndCarInfoByCarIds(@RequestParam("carIds") List<Long> carIds);
}
