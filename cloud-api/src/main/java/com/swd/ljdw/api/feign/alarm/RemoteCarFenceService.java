package com.swd.ljdw.api.feign.alarm;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFence;
import com.swd.ljdw.api.pojo.alarm.api.CarFenceVo;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceEditDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/22
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteCarFenceService.PATH)
public interface RemoteCarFenceService {
    String PATH = "/carFence";

    /**
     * 批量删除
     * @param carFenceIds 围栏id列表, String, id之间以’,‘分隔
     * @return Void
     */
    @PostMapping(value = "/delBatch")
    JsonResult<Void> delBatch(@RequestParam("carFenceIds") String carFenceIds);

    @GetMapping("/getByIdAndMapType")
    JsonResult<CarFenceRemoteDto> getByIdAndMapType(@RequestParam("carFenceId") Long carFenceId,
                                                    @RequestParam("mapType") Integer mapType);

    @PostMapping("/getCarFenceList")
    JsonResult<IPage<CarFenceRemoteDto>> getCarFenceList(@RequestBody CarFenceRemoteVo fenceVo);
    @PostMapping("/insert")
    JsonResult<Long> insert(@RequestBody CarFenceInsertDto carFence);

    @PostMapping("/getCarFenceListApi")
    JsonResult<List<RemoteCarFence>> getCarFenceListApi(@RequestBody CarFenceVo fenceVo);

    @PostMapping("/addApi")
    JsonResult<Long> addApi(@RequestBody RemoteCarFenceEditDto remoteCarFenceEditDto);

    @PostMapping("/delApi")
    JsonResult<Void> delApi(@RequestParam("carFenceId") Long carFenceId);

    @PostMapping("/updateApi")
    JsonResult<Void> updateApi(@RequestBody RemoteCarFenceEditDto remoteCarFenceEditDto);

    @GetMapping("/getByUserIdForApi")
    JsonResult<List<RemoteCarFence>> getByUserIdForApi(@RequestParam(value = "mapType", defaultValue = "1") Integer mapType);

    @GetMapping("/getByCarFenceIdApi")
    JsonResult<com.swd.ljdw.api.pojo.alarm.RemoteCarFence> getByCarFenceIdApi(@RequestParam(value = "carFenceId") Long carFenceId,
                                                                              @RequestParam(value = "mapType", defaultValue = "1") Integer mapType);

    @PostMapping("/getCarFenceListByCarFenceIds")
    JsonResult<List<com.swd.ljdw.api.pojo.alarm.RemoteCarFence>> getCarFenceListByCarFenceIds (@RequestBody CarFenceRemoteQueryVo queryVo);
}
