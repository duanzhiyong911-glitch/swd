package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteSearchCarReqDto;
import com.swd.ljdw.api.pojo.device.RemoteTreeCar;
import com.swd.ljdw.api.pojo.device.api.CarDto;
import com.swd.ljdw.api.pojo.device.api.TreeCar;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/23 14:43
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteSearchService.PATH)
public interface RemoteSearchService {

    String PATH = "/search";

    /**
     * 获取设备状态
     * @param reqDto 搜索设备入参
     * @return List<RemoteTreeCar>
     */
    @PostMapping("/searchCarWithStatus")
    JsonResult<List<RemoteTreeCar>> searchCarWithStatus(@SpringQueryMap RemoteSearchCarReqDto reqDto);

    @GetMapping("/selectByImeiBatchForApi")
    JsonResult<List<CarDto>> selectByImeiBatchForApi(@RequestParam("imeis") String imeis);

    @GetMapping("/searchCarWithStatusApi")
    JsonResult<List<TreeCar>> searchCars(@RequestParam("entId") Long entId,
                                         @RequestParam("targetEntId") Long targetEntId,
                                         @RequestParam("recursion") Boolean recursion,
                                         @RequestParam("name") String name,
                                         @RequestParam("mapType") Integer mapType);

    @GetMapping("/searchByNameOrImeiApi")
    JsonResult<List<TreeCar>> searchByNameOrImei(@RequestParam("entId") Long entId,
                                         @RequestParam("name") String name,
                                         @RequestParam("userType") Integer userType);

    @GetMapping("/getCarParentIdApi")
    JsonResult<List<Long>> getCarParentId(@RequestParam("entId") Long entId,
                                                 @RequestParam("carId") Long  carId);

    @GetMapping("/getUserParentIdApi")
    JsonResult<List<Long>> getUserParentId(@RequestParam("entId") Long entId,
                                          @RequestParam("targetEntId") Long  targetEntId);

    @GetMapping("/queryByUserNameOrNameApi")
    List<User> queryByUserNameOrName(@RequestParam("entId") Long entId,
                                     @RequestParam("condition") String condition);

    @GetMapping("/queryByMachineNameOrImeiApi")
    List<CarDto> queryByMachineNameOrImei(@RequestParam("entId") Long entId,
                                     @RequestParam("condition") String condition);


    @GetMapping("/queryByMachineNameOrImeiTypeApi")
    List<String> queryByMachineNameOrImeiType(@RequestParam("isAdmin") Boolean isAdmin,
                                              @RequestParam("entId") Long entId,
                                           @RequestParam("condition") String condition);

    @GetMapping("/queryByMachineNameOrImeiPageAndCountApi")
    JsonResult<List<CarDto>> queryByMachineNameOrImeiPageAndCount(@RequestParam("entType") Integer entType,
                                                    @RequestParam("entId") Long entId,
                                                            @RequestParam("condition") String condition,
                                                            @RequestParam("rowCount") Integer rowCount,
                                                            @RequestParam("pageNO") Integer pageNO);

    @PostMapping("/queryTop1ByImeiApi")
    CarDto queryTop1ByImei(@RequestBody TokenUser userToken,@RequestParam("condition") String condition);
}
