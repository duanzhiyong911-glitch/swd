package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.CarFenceStaDto;
import com.swd.ljdw.api.pojo.alarm.DelBatchAndSynDto;
import com.swd.ljdw.api.pojo.alarm.GetCarFenceIdsByUserIdAndCarIdDto;
import com.swd.ljdw.api.pojo.alarm.api.CarFenceVo;
import com.swd.ljdw.api.pojo.alarm.api.GetByUserIdAndCarIdDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFence;
import com.swd.ljdw.api.pojo.device.CarGroup;
import com.swd.ljdw.api.pojo.device.api.CarDto;
import com.swd.ljdw.api.pojo.device.api.TreeCar;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/22
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteCarFenceBoundService.PATH)
public interface RemoteCarFenceBoundService {
    String PATH = "/carFenceBound";

    @PostMapping(value = "/boundBatchFence")
    JsonResult<Void> boundBatchFence(@RequestParam("carId") Long carId, @RequestParam("carFenceIds") String carFenceIds);

    @PostMapping(value = "/unBoundBatch")
    JsonResult<Void> unBoundBatch(@RequestParam("carFenceId") Long carFenceId, @RequestParam("carIds") String carIds);

    @PostMapping(value = "/unBoundBatchFence")
    JsonResult<Void> unBoundBatchFence(@RequestParam("carId") Long carId, @RequestParam("carFenceIds") String carFenceIds);

    @PostMapping("/getCarFenceIdsByUserIdAndCarId")
    JsonResult<List<Long>> getCarFenceIdsByUserIdAndCarId(@RequestBody GetCarFenceIdsByUserIdAndCarIdDto getCarFenceIdsByUserIdAndCarIdDto);

    @PostMapping("/delBatchAndSyn")
    JsonResult<Void> delBatchAndSyn(@RequestBody DelBatchAndSynDto delBatchAndSynDto);

    @PostMapping("/groupByCarFenceId")
    JsonResult<List<CarFenceStaDto>> groupByCarFenceId(@RequestBody List<Long> carFenceIds);

    @PostMapping("/boundBatchApi")
    JsonResult<Void> boundBatchApi(@RequestParam("carFenceId") Long carFenceId, @RequestParam("carIds") String carIds, @RequestParam("entId") Long entId);

    @PostMapping("/getByUserIdAndCarIdApi")
    JsonResult<List<RemoteCarFence>> getByUserIdAndCarIdApi(@RequestBody GetByUserIdAndCarIdDto getByUserIdAndCarIdDto);

    @PostMapping("/queryCarPageApi")
    JsonResult<List<CarDto>> queryCarPageApi(@RequestParam("carFenceId") Long carFenceId, @RequestParam("rowCount") Integer rowCount, @RequestParam("pageNO") Integer pageNO);

    @GetMapping("/queryPageApi")
    JsonResult<List<TreeCar>> queryPageApi(@RequestParam(required = false,value = "userId") Long userId,
                                           @RequestParam(required = false,value="carFenceId") Long carFenceId,
                                           @RequestParam(required = false,value = "bound") Boolean bound,
                                           @RequestParam(required = false,defaultValue = "20", value = "rowCount") Integer rowCount,
                                           @RequestParam(required = false,defaultValue = "1", value = "pageNO") Integer pageNO,
                                           @RequestParam(required = false, value ="carId" ) Long carId);

    @GetMapping("/queryCarFencePageApi")
    JsonResult<List<RemoteCarFence>> queryCarFencePageApi(@RequestParam("carId")Long carId,
                                                          @RequestParam("rowCount") Integer rowCount,
                                                          @RequestParam("pageNO") Integer pageNO,
                                                          @RequestParam("mapType")Integer mapType);

    @GetMapping("/getCarGroupAndStatusApi")
    JsonResult<List<CarGroup>> getCarGroupAndStatusApi(@RequestParam(required = false,value = "targetUserId") Long targetUserId,
                                                       @RequestParam(required = false,value = "orderType") Integer orderType,
                                                       @RequestParam(required = false,defaultValue = "0", value = "groupId") Long groupId,
                                                       @RequestParam(required = false,defaultValue = "1", value = "mapType")Integer mapType,
                                                       @RequestParam(required = false,value = "carFenceId") Long carFenceId);

    @GetMapping("/searchCarWithStatusApi")
    JsonResult<List<TreeCar>> searchCarWithStatusApi(@RequestParam("targetUserId") Long targetUserId,
                                                     @RequestParam(value = "recursion", defaultValue = "false") Boolean recursion,
                                                     @RequestParam("name") String name,
                                                     @RequestParam(value = "mapType", defaultValue = "1") Integer mapType,
                                                     @RequestParam("carFenceId") Long carFenceId);
}
