package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.RemoteExportResDto;
import com.swd.ljdw.api.pojo.RemoteExportResListDto;
import com.swd.ljdw.api.pojo.device.AccGroupByCarSta;
import com.swd.ljdw.api.pojo.device.AccHistoryDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 11:13
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteAccStaService.PATH)
public interface RemoteAccStaService {

    String PATH = "/accSta";


    @RequestMapping(value = "/queryGroupByCarFeign", method = {RequestMethod.GET})
    JsonResult<List<AccGroupByCarSta>> queryGroupByCarFeign(@RequestParam("userId") Long userId,
                                                       @RequestParam("startTime") String startTime,
                                                       @RequestParam("endTime") String endTime,
                                                       @RequestParam("rowCount") Integer rowCount,
                                                       @RequestParam("pageNO") Integer pageNO);


    @RequestMapping(value = "/queryGroupByCarExportFeign", method = {RequestMethod.GET})
    JsonResult<RemoteExportResDto>  queryGroupByCarExportFeign(@RequestParam("userId") Long userId,
                                                               @RequestParam("startTime") String startTime,
                                                               @RequestParam("endTime") String endTime);

    @RequestMapping(value = "/queryDetailFeign", method = {RequestMethod.GET})
    JsonResult<List<AccHistoryDto>> queryDetailFeign(@RequestParam("carId") Long carId,
                                                @RequestParam("startTime") String startTime,
                                                @RequestParam("endTime") String endTime,
                                                @RequestParam(value = "state", required = false) Integer state,
                                                @RequestParam("rowCount") Integer rowCount,
                                                @RequestParam("pageNO") Integer pageNO,
                                                @RequestParam(value = "mapType",required = false) Integer mapType);

    @RequestMapping(value = "/queryDetailExportFeign", method = {RequestMethod.GET})
    JsonResult<RemoteExportResListDto> queryDetailExportFeign(@RequestParam("carId") Long carId,
                                                              @RequestParam("startTime") String startTime,
                                                              @RequestParam("endTime") String endTime,
                                                              @RequestParam(value = "state", required = false) Integer state);
}
