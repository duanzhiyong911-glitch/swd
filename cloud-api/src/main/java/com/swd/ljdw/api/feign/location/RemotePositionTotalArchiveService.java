package com.swd.ljdw.api.feign.location;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.location.position.PositionTotalArchiveDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceName.LOCATION_SERVICE, path = RemotePositionTotalArchiveService.PATH)
public interface RemotePositionTotalArchiveService {
    String PATH = "/positionTotalArchive";

    @PostMapping("/insert")
    public JsonResult<Integer> insert(@RequestBody PositionTotalArchiveDto logDto);

    @GetMapping("/selectById")
    JsonResult<PositionTotalArchiveDto> selectById(@RequestParam(value = "carId") Long carId);

    @GetMapping("/deleteByImei")
    JsonResult<Integer> deleteByImei(@RequestParam(value = "imei") String imei);

    @PostMapping("/selectByIds")
    JsonResult<List<PositionTotalArchiveDto>> selectByIds(@RequestBody List<Long> carIds);

    @PostMapping("/delByImeiList")
    JsonResult<Void> delByImeiList(@RequestBody List<String> imeiList);

    @PostMapping("/delByImeiStr")
    JsonResult<Void> delByImeiStr(@RequestParam(value = "imeiStr") String imeiStr);
}
