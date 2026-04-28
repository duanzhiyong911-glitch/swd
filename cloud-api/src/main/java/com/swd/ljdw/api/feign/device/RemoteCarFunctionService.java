package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.enterprise.EntCountResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.BaseResult;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 11:13
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarFunctionService.PATH)
public interface RemoteCarFunctionService {

    String PATH = "/carFunction";
    
    /**
     * 根据imei号查询设备信息
     *
     * @param functionId functionId
     * @return entId entId
     */
    @GetMapping("/listCarByVersion")
    JsonResult<List<CarDto>> listCarByVersion(@RequestParam("functionId") Long functionId,
                                              @RequestParam(value = "entId", required = false) Long entId,
                                              @RequestParam(value = "subFlag", required = false, defaultValue = "0") Integer subFlag,
                                              @RequestParam(value = "groupId", required = false, defaultValue = "-1") Long groupId);
    
    /**
     * 根据imei号查询设备信息
     *
     * @param functionId functionId
     * @return entId entId
     */
    @GetMapping("/listCarByVersionByActive")
    JsonResult<List<CarDto>> listCarByVersionByActive(@RequestParam("functionId") Long functionId,
                                              @RequestParam(value = "entId", required = false) Long entId,
                                              @RequestParam(value = "subFlag", required = false, defaultValue = "0") Integer subFlag,
                                              @RequestParam(value = "groupId", required = false, defaultValue = "-1") Long groupId,
                                              @RequestParam(value = "active", required = false) Boolean active,
                                              @RequestParam(value = "machineTypeIds", required = false) List<Integer> machineTypeIds);

    /**
     * 根据imei号查询设备信息
     *
     * @param functionId functionId
     * @return entId entId
     */
    @GetMapping("/listCarByVersionByMachineTypes")
    JsonResult<List<CarDto>> listCarByVersionByMachineTypes(@RequestParam("functionId") Long functionId,
                                              @RequestParam(value = "entId", required = false) Long entId,
                                              @RequestParam(value = "subFlag", required = false, defaultValue = "0") Integer subFlag,
                                              @RequestParam(value = "groupId", required = false, defaultValue = "-1") Long groupId,
                                              @RequestParam(value = "active", required = false) Boolean active,
                                              @RequestParam(value = "machineTypes", required = false) List<Integer> machineTypes,
                                              @RequestParam(value = "searchContent", required = false) String searchContent,
                                                        @RequestParam(value = "pageIndex", required = false) Integer pageIndex,
                                                        @RequestParam(value = "pageSize", required = false) Integer pageSize);

    /**
     * 根据imei号查询设备信息
     *
     * @param functionId functionId
     * @return entId entId
     */
    @GetMapping("/listCarByVersionByMachineTypesPage")
    JsonResult<List<CarDto>> listCarByVersionByMachineTypesPage(@RequestParam("functionId") Long functionId,
                                                            @RequestParam(value = "entId", required = false) Long entId,
                                                            @RequestParam(value = "subFlag", required = false, defaultValue = "0") Integer subFlag,
                                                            @RequestParam(value = "groupId", required = false, defaultValue = "-1") Long groupId,
                                                            @RequestParam(value = "active", required = false) Boolean active,
                                                            @RequestParam(value = "machineTypes", required = false) List<Integer> machineTypes,
                                                            @RequestParam(value = "searchContent", required = false) String searchContent,
                                                            @RequestParam(value = "pageIndex", required = false) Integer pageIndex,
                                                            @RequestParam(value = "pageSize", required = false) Integer pageSize);
    
    /**
     * 查询客户是否有该版本设备
     * @param functionId functionId
     * @return entId entId
     */
    @GetMapping("/checkEntVersionCar")
    JsonResult<Boolean> checkEntVersionCar(@RequestParam("functionId") Long functionId,
                                              @RequestParam(value = "entId") Long entId,
                                              @RequestParam(value = "subFlag", required = false, defaultValue = "0") Integer subFlag,
                                              @RequestParam(value = "groupId", required = false, defaultValue = "-1") Long groupId);
    
    /**
     * 校验车辆版本状态
     * @param carId
     * @param functionId
     * @return
     */
    @PostMapping("/checkCarVersion")
    Boolean checkCarVersion(@RequestParam("carId") Long carId, @RequestParam("functionId") Long functionId);

    /**
     * 校验车辆版本状态
     *
     * @param remoteValidCarVersionReqDto
     */
    @PostMapping("/validCarVersion")
    JsonResult<List<RemoteValidCarVersionRespDto>> validCarVersion(@RequestBody RemoteValidCarVersionReqDto remoteValidCarVersionReqDto);

    /**
     * 返回有这个功能ID的车辆
     * @param remoteValidCarVersionReqDto
     * @return
     */
    @PostMapping("/filterCarVersion")
    JsonResult<List<Long>> filterCarVersion(@RequestBody RemoteValidCarVersionReqDto remoteValidCarVersionReqDto);

}
